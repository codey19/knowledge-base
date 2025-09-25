package com.boptimum.kb;

import com.boptimum.kb.model.JavaCodeChunk;
import com.boptimum.kb.model.JsCodeChunk;
import com.boptimum.kb.services.JavaChunkExtractor;
import com.boptimum.kb.services.JsChunkExtractor;
import com.vaadin.flow.component.page.AppShellConfigurator;
import com.vaadin.flow.component.page.Push;
import com.vaadin.flow.shared.communication.PushMode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@SpringBootApplication
@Push(PushMode.AUTOMATIC)
public class KbApplication implements AppShellConfigurator {

	public static void main(String[] args) {
		SpringApplication.run(KbApplication.class, args);
	}

	// Ingest the document into the vector store, in below docker by Andrew Kane
	// docker run -it --rm --name postgres -p 5432:5432 -e POSTGRES_USER=postgres -e POSTGRES_PASSWORD=postgres ankane/pgvector
	@Bean
	CommandLineRunner ingestTermOfServiceToVectorStore(
			VectorStore vectorStore,
            JavaChunkExtractor javaChunkExtractor,
            JsChunkExtractor jsChunkExtractor,
			@Value("${kb.source_root}") String srcRoot
	) {
		// @formatter:off
		return args ->
        {
            Path root = Paths.get(srcRoot);
            log.info("Root path: {}", root);
            try (var pathStream = Files.walk(root)) { // auto-closes the stream
                pathStream.filter(Files::isRegularFile)
                        .forEach(file -> {
                            if (file.toString().endsWith(".java")) {
                                loadJavaToVectorStore(vectorStore, javaChunkExtractor, root, file.toFile());
                            }
                            else if (file.toString().endsWith(".js")) {
                                loadJsToVectorStore(vectorStore, jsChunkExtractor, root, file.toFile());
                            }
                        });
                ;
            } catch (IOException e) {
                log.error(e.getMessage());
            }

        };

		// @formatter:on
	}

    private void loadJsToVectorStore(
            VectorStore vectorStore,
            JsChunkExtractor jsChunkExtractor,
            Path root,
            File file
    ) {
        log.info("Loading vector store from {}" ,file);
        List<Document> documents = new ArrayList<>();
        List<JsCodeChunk> chunks = jsChunkExtractor.extractChunks(root, file);
        log.info("Found {} chunks", chunks.size());
        for (JsCodeChunk chunk : chunks) {
            var doc = new Document(chunk.getCode());
            doc.getMetadata().put("root", chunk.getRootPath());
            doc.getMetadata().put("file", chunk.getFilePath());
            doc.getMetadata().put("type", chunk.getType());
            doc.getMetadata().put("className", chunk.getClassName());
            documents.add(doc);
        }
        vectorStore.add(documents);
    }

    private void loadJavaToVectorStore(
            VectorStore vectorStore,
            JavaChunkExtractor javaChunkExtractor,
            Path root,
            File file
    ) {
        log.info("Loading vector store from {}" ,file);
        List<Document> documents = new ArrayList<>();
        List<JavaCodeChunk> chunks = javaChunkExtractor.extractChunks(root, file);
        log.info("Found {} chunks", chunks.size());
        for (JavaCodeChunk chunk : chunks) {
            var doc = new Document(chunk.getCode());
            doc.getMetadata().put("root", chunk.getRootPath());
            doc.getMetadata().put("file", chunk.getFilePath());
            doc.getMetadata().put("package", chunk.getPkgName());
            doc.getMetadata().put("class", chunk.getClassName());
            doc.getMetadata().put("method", chunk.getMethodName());
            documents.add(doc);
        }
        vectorStore.add(documents);
    }


}

