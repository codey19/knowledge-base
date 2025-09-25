package com.boptimum.kb.services;

import com.boptimum.kb.model.JavaCodeChunk;
import com.github.javaparser.ParserConfiguration;
import com.github.javaparser.StaticJavaParser;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.ClassOrInterfaceDeclaration;
import com.github.javaparser.ast.body.MethodDeclaration;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.FileInputStream;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Slf4j
@Component
public class JavaChunkExtractor {

    public JavaChunkExtractor() {
        ParserConfiguration config = new ParserConfiguration();
        config.setLanguageLevel(ParserConfiguration.LanguageLevel.JAVA_21);
        StaticJavaParser.setConfiguration(config);
    }

    public List<JavaCodeChunk> extractChunks(Path root, File javaFile) {
        List<JavaCodeChunk> chunks = new ArrayList<>();

        try (FileInputStream in = new FileInputStream(javaFile)) {
            CompilationUnit cu = StaticJavaParser.parse(in);
            var pkg = cu.getPackageDeclaration().orElse(null);
            var pkgName = pkg == null ? "NULL" :  pkg.getNameAsString();

            // Extract all classes/interfaces
            for (ClassOrInterfaceDeclaration clazz : cu.findAll(ClassOrInterfaceDeclaration.class)) {
                String className = clazz.getNameAsString();
                String classCode = clazz.toString(); // whole class code

                // Add class-level chunk
                chunks.add(new JavaCodeChunk(root.toString(), javaFile.getAbsolutePath(), pkgName, className, "NULL", classCode));

                // Extract methods inside class
                for (MethodDeclaration method : clazz.getMethods()) {
                    String methodName = method.getNameAsString();
                    String methodCode = method.toString();

                    // Include Javadoc/comments automatically
                    chunks.add(new JavaCodeChunk(root.toString(), javaFile.getAbsolutePath(), pkgName, className, methodName, methodCode));
                }
            }
        } catch (Exception e) {
            log.error("Error while extracting chunks from {}" ,javaFile.getAbsolutePath(), e);
        }
        return chunks;
    }

}
