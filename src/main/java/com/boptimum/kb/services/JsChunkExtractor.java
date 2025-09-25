package com.boptimum.kb.services;

import com.boptimum.kb.model.JsCodeChunk;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
@Component
public class JsChunkExtractor {
    public List<JsCodeChunk> extractChunks(Path root, File jsFile) {
        List<JsCodeChunk> chunks = new ArrayList<>();
        try (
                var in = new FileInputStream(jsFile);
                var inr = new InputStreamReader(in);
                var reader = new BufferedReader(inr)
        ) {
            var sb = new StringBuilder();
            String line;
            while((line = reader.readLine()) != null) {
                sb.append(line).append("\n");
            }

            // Match class declarations
            Pattern classPattern = Pattern.compile("class\\s+(\\w+)\\s*\\{", Pattern.MULTILINE);
            Matcher classMatcher = classPattern.matcher(sb.toString());
            while (classMatcher.find()) {
                int start = classMatcher.start();
                String className = classMatcher.group(1);
                int braceCount = 1;
                int end = start + classMatcher.group().length();

                while (end < sb.length() && braceCount > 0) {
                    char c = sb.charAt(end++);
                    if (c == '{') braceCount++;
                    else if (c == '}') braceCount--;
                }
                String chunkCode = sb.substring(start, end);
                chunks.add(new JsCodeChunk(
                        root.toString(),
                        jsFile.getAbsolutePath(),
                        "class",
                        className,
                        chunkCode));
            }

            // Match export blocks
            Pattern exportPattern = Pattern.compile("(export\\s+(default\\s+)?(function|const|class)\\s+\\w+\\s*\\{[^}]*\\})", Pattern.MULTILINE);
            Matcher exportMatcher = exportPattern.matcher(sb.toString());
            while (exportMatcher.find()) {
                String chunkCode = exportMatcher.group(1);
                chunks.add(new JsCodeChunk(
                        root.toString(),
                        jsFile.getAbsolutePath(),
                        "export",
                        "export_block",
                        chunkCode));
            }
            if (chunks.isEmpty()) {
                chunks.add(new JsCodeChunk(
                        root.toString(),
                        jsFile.getAbsolutePath(),
                        "file",
                        "notfound",
                        sb.toString()));
            }
        } catch(Exception e) {
            log.error("Error while extracting chunks from {}", jsFile.getAbsolutePath(), e);
            chunks.add(new JsCodeChunk(
                root.toString(),
                jsFile.getAbsolutePath(),
                "error",
                "error",
                "e.toString()"));
        }
        return chunks;
    }

}
