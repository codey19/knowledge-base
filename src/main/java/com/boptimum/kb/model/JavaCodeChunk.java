package com.boptimum.kb.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.ToString;

@ToString
@Getter
@AllArgsConstructor
public class JavaCodeChunk {
    private String rootPath;
    private String filePath;
    private String pkgName;
    private String className;
    private String methodName; // "NULL" if chunk is whole class
    private String code;
}