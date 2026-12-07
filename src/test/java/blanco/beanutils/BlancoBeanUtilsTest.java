package blanco.beanutils;

import static org.junit.Assert.*;

import blanco.cg.BlancoCgObjectFactory;
import blanco.cg.valueobject.BlancoCgClass;
import blanco.cg.valueobject.BlancoCgField;
import blanco.cg.valueobject.BlancoCgSourceFile;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import javax.tools.ToolProvider;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

public class BlancoBeanUtilsTest {
    @Rule public TemporaryFolder temporary = new TemporaryFolder();

    @Test public void copiesListWithBareGenericName() throws Exception {
        assertGeneratedCopy("java.lang.String");
    }

    @Test public void copiesListWithBracketedGenericName() throws Exception {
        assertGeneratedCopy("<java.lang.String>");
    }

    @SuppressWarnings("unchecked")
    private void assertGeneratedCopy(String generics) throws Exception {
        BlancoCgObjectFactory factory = BlancoCgObjectFactory.getInstance();
        BlancoCgSourceFile source = factory.createSourceFile("sample", null);
        BlancoCgClass type = factory.createClass("CopyTarget", "test");
        BlancoCgField field = factory.createField("items", "java.util.List", "test");
        field.getType().setGenerics(generics);
        type.getFieldList().add(field);
        BlancoBeanUtils.generateCopyToMethod(source, type);

        StringBuilder java = new StringBuilder("package sample; public class CopyTarget {\n"
                + "public java.util.List<String> items = new java.util.ArrayList<String>();\n"
                + "public void copyTo(CopyTarget target) {\n");
        for (String line : type.getMethodList().get(0).getLineList()) java.append(line).append('\n');
        java.append("}\n}\n");
        Path directory = temporary.newFolder().toPath();
        Path javaFile = directory.resolve("CopyTarget.java");
        Files.write(javaFile, java.toString().getBytes(StandardCharsets.UTF_8));
        assertNotNull("Tests require a JDK", ToolProvider.getSystemJavaCompiler());
        assertEquals("Generated copyTo must compile", 0,
                ToolProvider.getSystemJavaCompiler().run(null, null, null,
                        "--release", "8", "-d", directory.toString(), javaFile.toString()));
        try (URLClassLoader loader = new URLClassLoader(new URL[]{directory.toUri().toURL()})) {
            Class<?> generated = loader.loadClass("sample.CopyTarget");
            Object original = generated.getDeclaredConstructor().newInstance();
            Object copy = generated.getDeclaredConstructor().newInstance();
            List<String> originalList = (List<String>) generated.getField("items").get(original);
            List<String> copiedList = (List<String>) generated.getField("items").get(copy);
            originalList.addAll(Arrays.asList("first", null, "last"));
            generated.getMethod("copyTo", generated).invoke(original, copy);
            assertEquals(originalList, copiedList);
            assertNotSame(originalList, copiedList);
            copiedList.add("copy only");
            assertEquals(Arrays.asList("first", null, "last"), originalList);
        }
    }
}
