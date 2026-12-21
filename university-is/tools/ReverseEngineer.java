import java.io.File;
import java.lang.reflect.*;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

/**
 * Обратный инжиниринг: строит диаграмму классов PlantUML по скомпилированным классам.
 * Запуск: java tools/ReverseEngineer.java out diagrams/src/classes-reverse.puml
 */
public class ReverseEngineer {
    private static final String PKG = "university";

    public static void main(String[] args) throws Exception {
        URL root = new File(args[0]).toURI().toURL();
        try (URLClassLoader loader = new URLClassLoader(new URL[]{root})) {
            List<Class<?>> classes = new ArrayList<>();
            String[] files = new File(args[0], PKG).list();
            Arrays.sort(files);
            for (String file : files) {
                if (!file.endsWith(".class") || file.contains("$") || file.endsWith("Test.class")) continue;
                classes.add(loader.loadClass(PKG + "." + file.replace(".class", "")));
            }
            StringBuilder out = new StringBuilder("@startuml\n' Сгенерировано tools/ReverseEngineer.java по коду\n"
                    + "skinparam shadowing false\nskinparam classAttributeIconSize 0\nskinparam dpi 110\nhide empty members\n");
            StringBuilder links = new StringBuilder();
            for (Class<?> c : classes) describe(c, classes, out, links);
            out.append(links).append("@enduml\n");
            Files.writeString(Path.of(args[1]), out.toString(), StandardCharsets.UTF_8);
        }
    }

    private static void describe(Class<?> c, List<Class<?>> known, StringBuilder out, StringBuilder links) {
        String kind = c.isEnum() ? "enum" : Modifier.isAbstract(c.getModifiers()) ? "abstract class" : "class";
        out.append(kind).append(' ').append(c.getSimpleName()).append(" {\n");
        for (Field f : c.getDeclaredFields()) {
            if (f.isSynthetic()) continue;
            if (f.isEnumConstant()) { out.append("  ").append(f.getName()).append('\n'); continue; }
            out.append("  ").append(sign(f.getModifiers())).append(stat(f.getModifiers()))
               .append(f.getName()).append(" : ").append(type(f.getGenericType())).append('\n');
            for (Class<?> target : known) {
                if (target == c) continue;
                boolean many = f.getGenericType() instanceof ParameterizedType p
                        && Arrays.asList(p.getActualTypeArguments()).contains(target);
                if (many || f.getType() == target) {
                    links.append(c.getSimpleName()).append(" --> \"").append(many ? "*" : "1").append("\" ")
                         .append(target.getSimpleName()).append(" : ").append(f.getName()).append('\n');
                }
            }
        }
        if (!c.isEnum()) {
            for (Constructor<?> k : c.getDeclaredConstructors()) {
                out.append("  ").append(sign(k.getModifiers())).append(c.getSimpleName())
                   .append('(').append(params(k.getParameters())).append(")\n");
            }
        }
        Method[] methods = c.getDeclaredMethods();
        Arrays.sort(methods, Comparator.comparing(Method::getName));
        for (Method m : methods) {
            if (m.isSynthetic() || m.getName().startsWith("lambda$")) continue;
            if (c.isEnum() && (m.getName().equals("values") || m.getName().equals("valueOf"))) continue;
            out.append("  ").append(sign(m.getModifiers())).append(stat(m.getModifiers()))
               .append(Modifier.isAbstract(m.getModifiers()) ? "{abstract} " : "")
               .append(m.getName()).append('(').append(params(m.getParameters())).append(") : ")
               .append(type(m.getGenericReturnType())).append('\n');
        }
        out.append("}\n");
        if (known.contains(c.getSuperclass()))
            links.append(c.getSuperclass().getSimpleName()).append(" <|-- ").append(c.getSimpleName()).append('\n');
    }

    private static String sign(int m) {
        return Modifier.isPublic(m) ? "+" : Modifier.isProtected(m) ? "#" : Modifier.isPrivate(m) ? "-" : "~";
    }

    private static String stat(int m) { return Modifier.isStatic(m) ? "{static} " : ""; }

    private static String params(Parameter[] params) {
        StringJoiner j = new StringJoiner(", ");
        for (Parameter p : params) j.add(p.getName() + " : " + type(p.getParameterizedType()));
        return j.toString();
    }

    private static String type(Type t) {
        return t.getTypeName().replaceAll("[a-z]+\\.", "");
    }
}
