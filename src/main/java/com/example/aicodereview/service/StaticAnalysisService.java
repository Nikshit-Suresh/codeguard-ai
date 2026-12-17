package com.example.aicodereview.service;

import com.github.javaparser.JavaParser;
import com.github.javaparser.ParseResult;
import com.github.javaparser.ParserConfiguration;
import com.github.javaparser.Range;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.Node;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.ast.expr.BinaryExpr;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class StaticAnalysisService {

    private JavaParser createJavaParser() {

        ParserConfiguration configuration = new ParserConfiguration();

        configuration.setLanguageLevel(ParserConfiguration.LanguageLevel.JAVA_21);

        return new JavaParser(configuration);
    }

    public ParseResult<CompilationUnit> parseJavaCode(String code) {

        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException(
                    "Java source code cannot be empty."
            );
        }
        JavaParser javaParser = createJavaParser();

        return javaParser.parse(code);
    }

    public ParseResult<MethodDeclaration> parseJavaMethod(String code) {

        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException(
                    "Java source code cannot be empty."
            );
        }
        JavaParser javaParser = createJavaParser();

        return javaParser.parseMethodDeclaration(code);
    }

    public ParseResult<? extends Node> parseJavaSource(String code) {

        ParseResult<CompilationUnit> classResult = parseJavaCode(code);

        if (classResult.isSuccessful()) {
            return classResult;
        }

        ParseResult<MethodDeclaration> methodResult = parseJavaMethod(code);

        if (methodResult.isSuccessful()) {
            return methodResult;
        }
        return classResult;
    }

    // Traverses the AST and extracts all method declarations
    // from the submitted Java source code.
    public List<MethodDeclaration> extractMethods(Node root) {
        return root.findAll(MethodDeclaration.class);
    }

    // Traverses the AST and extracts all binary expressions and operations.
    public List<BinaryExpr> extractBinaryExpressions(Node root) {

        return root.findAll(BinaryExpr.class);
    }

    // Extracts the starting and ending source code positions of an AST node,
    // including line and column numbers.
    public Optional<Range> extractSourceRange(Node node) {

        return node.getRange();
    }

    // Identifies all division expressions in the AST
    // by filtering binary expressions with the DIVIDE operator.
    public List<BinaryExpr> extractDivisionExpressions(Node root) {

        return extractBinaryExpressions(root)
                .stream()
                .filter(expression ->
                        expression.getOperator() == BinaryExpr.Operator.DIVIDE)
                .toList();
    }
}
