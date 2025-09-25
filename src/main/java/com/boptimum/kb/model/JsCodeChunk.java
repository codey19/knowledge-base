package com.boptimum.kb.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.ToString;

@ToString
@Getter
@AllArgsConstructor
public class JsCodeChunk {
    private String rootPath;
    private String filePath;
    private String type;
    private String className;
    private String code;
}
