package com.example.aicodereview.service;

import com.github.javaparser.ParseResult;
import com.github.javaparser.Range;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.Node;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.ast.expr.BinaryExpr;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

public class StaticAnalysisServiceTest {

    private final StaticAnalysisService staticAnalysisService =
            new StaticAnalysisService();

    @Test
    void shouldParseValidJavaClass() {

        // Arrange
        String code = """
                public class Calculator {
                    public int divide(int a, int b) {
                        return a / b;
                    }
                }
                """;

        // Act
        ParseResult<CompilationUnit> result =
                staticAnalysisService.parseJavaCode(code);

        // Assert
        assertTrue(result.isSuccessful());
        assertTrue(result.getResult().isPresent());
        assertTrue(result.getProblems().isEmpty());
    }

    @Test
    void shouldDetectInvalidJavaSyntax() {

        // Arrange
        String code = """
                public class Calculator {
                    public int divide(int a, int b) {
                        return a / ;
                    }
                }
                """;

        // Act
        ParseResult<CompilationUnit> result =
                staticAnalysisService.parseJavaCode(code);

        // Assert
        assertFalse(result.isSuccessful());
        assertFalse(result.getProblems().isEmpty());
    }

    @Test
    void shouldRejectEmptySourceCode() {

        // Act and Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> staticAnalysisService.parseJavaCode("")
        );

        assertEquals(
                "Java source code cannot be empty.",
                exception.getMessage()
        );
    }

    @Test
    void shouldRejectNullSourceCode() {

        // Act and Assert
        assertThrows(
                IllegalArgumentException.class,
                () -> staticAnalysisService.parseJavaCode(null)
        );
    }


    //Method Declaration Tests
    @Test
    void shouldParseValidJavaMethod() {

        // Arrange
        String code = """
                public int divide(int a, int b) {
                    return a / b;
                }
                """;

        // Act
        ParseResult<MethodDeclaration> result =
                staticAnalysisService.parseJavaMethod(code);

        // Assert
        assertTrue(result.isSuccessful());
        assertTrue(result.getResult().isPresent());
        assertTrue(result.getProblems().isEmpty());
    }

    @Test
    void shouldDetectInvalidJavaMethod() {

        // Arrange
        String code = """
                public int divide(int a, int b) {
                    return a / ;
                }
                """;

        // Act
        ParseResult<MethodDeclaration> result =
                staticAnalysisService.parseJavaMethod(code);

        // Assert
        assertFalse(result.isSuccessful());
        assertFalse(result.getProblems().isEmpty());
    }

    @Test
    void shouldExtractMethodInformation() {

        // Arrange
        String code = """
                public int divide(int a, int b) {
                    return a / b;
                }
                """;

        // Act
        ParseResult<MethodDeclaration> result =
                staticAnalysisService.parseJavaMethod(code);

        assertTrue(result.isSuccessful());

        MethodDeclaration method =
                result.getResult().orElseThrow();

        // Assert
        assertEquals("divide", method.getNameAsString());
        assertEquals("int", method.getTypeAsString());
        assertEquals(2, method.getParameters().size());
        assertEquals("a", method.getParameter(0).getNameAsString());
        assertEquals("b", method.getParameter(1).getNameAsString());
        assertTrue(method.getBody().isPresent());
    }

    @Test
    void shouldRejectBlankJavaMethod() {

        // Act and Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> staticAnalysisService.parseJavaMethod("   ")
        );

        assertEquals(
                "Java source code cannot be empty.",
                exception.getMessage()
        );
    }

    //Testing automatic Java Source format Detection.
    @Test
    void shouldAutomaticallyParseJavaClass() {

        // Arrange
        String code = """
                public class Calculator {
                    public int add(int a, int b) {
                        return a + b;
                    }
                }
                """;

        // Act
        ParseResult<? extends Node> result =
                staticAnalysisService.parseJavaSource(code);

        // Assert
        assertTrue(result.isSuccessful());
        assertInstanceOf(
                CompilationUnit.class,
                result.getResult().orElseThrow()
        );
    }

    @Test
    void shouldAutomaticallyParseJavaMethod() {

        // Arrange
        String code = """
                public int divide(int a, int b) {
                    return a / b;
                }
                """;

        // Act
        ParseResult<? extends Node> result =
                staticAnalysisService.parseJavaSource(code);

        // Assert
        assertTrue(result.isSuccessful());
        assertInstanceOf(
                MethodDeclaration.class,
                result.getResult().orElseThrow()
        );
    }

    @Test
    void shouldHandleInvalidJavaSource() {

        // Arrange
        String code = """
                public int divide(int a, int b) {
                    return a / ;
                }
                """;

        // Act
        ParseResult<? extends Node> result =
                staticAnalysisService.parseJavaSource(code);

        // Assert
        assertFalse(result.isSuccessful());
        assertFalse(result.getProblems().isEmpty());
    }

    @Test
    void shouldRejectBlankJavaSource() {

        // Act and Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> staticAnalysisService.parseJavaSource("   ")
        );

        assertEquals(
                "Java source code cannot be empty.",
                exception.getMessage()
        );
    }

    //Tests whether all method declaration are extracted from a complete Java class
    @Test
    void shouldExtractMethodsFromJavaClass() {

        // Arrange
        String code = """
                public class Calculator {
                    public int add(int a, int b) {
                        return a + b;
                    }
                
                    public int divide(int a, int b) {
                        return a / b;
                    }
                }
                """;

        ParseResult<? extends Node> result =
                staticAnalysisService.parseJavaSource(code);

        assertTrue(result.isSuccessful());

        Node root = result.getResult().orElseThrow();

        // Act
        List<MethodDeclaration> methods =
                staticAnalysisService.extractMethods(root);

        // Assert
        assertEquals(2, methods.size());
        assertEquals("add", methods.get(0).getNameAsString());
        assertEquals("divide", methods.get(1).getNameAsString());
    }

    // Tests whether method extraction includes the root node when the submitted code is a standalone method.
    @Test
    void shouldExtractStandaloneMethod() {

        // Arrange
        String code = """
                public int divide(int a, int b) {
                    return a / b;
                }
                """;

        ParseResult<? extends Node> result =
                staticAnalysisService.parseJavaSource(code);

        assertTrue(result.isSuccessful());

        Node root = result.getResult().orElseThrow();

        // Act
        List<MethodDeclaration> methods =
                staticAnalysisService.extractMethods(root);

        // Assert
        assertEquals(1, methods.size());
        assertEquals("divide", methods.get(0).getNameAsString());
    }

    // Tests whether an empty list is returned when a Java class contains no method declarations.
    @Test
    void shouldHandleClassWithoutMethods() {

        // Arrange
        String code = """
                public class Calculator {
                    private int value = 10;
                }
                """;

        ParseResult<? extends Node> result =
                staticAnalysisService.parseJavaSource(code);

        assertTrue(result.isSuccessful());

        Node root = result.getResult().orElseThrow();

        // Act
        List<MethodDeclaration> methods =
                staticAnalysisService.extractMethods(root);

        // Assert
        assertTrue(methods.isEmpty());
    }

    // Tests whether all binary expressions are extracted
    // from a Java method containing multiple operations.
    @Test
    void shouldExtractMultipleBinaryExpressions() {

        // Arrange
        String code = """
                public int calculate(int a, int b) {
                    int sum = a + b;
                    int difference = a - b;
                    return sum / difference;
                }
                """;

        ParseResult<? extends Node> result =
                staticAnalysisService.parseJavaSource(code);

        assertTrue(result.isSuccessful());

        Node root = result.getResult().orElseThrow();

        // Act
        List<BinaryExpr> expressions =
                staticAnalysisService.extractBinaryExpressions(root);

        // Assert
        assertEquals(3, expressions.size());

        assertEquals(BinaryExpr.Operator.PLUS,
                expressions.get(0).getOperator());

        assertEquals(BinaryExpr.Operator.MINUS,
                expressions.get(1).getOperator());

        assertEquals(BinaryExpr.Operator.DIVIDE,
                expressions.get(2).getOperator());
    }

    // Tests whether the division operator and its left
    // and right operands are correctly identified.
    @Test
    void shouldExtractDivisionOperatorAndOperands() {

        // Arrange
        String code = """
                public int divide(int a, int b) {
                    return a / b;
                }
                """;

        ParseResult<? extends Node> result =
                staticAnalysisService.parseJavaSource(code);

        assertTrue(result.isSuccessful());

        Node root = result.getResult().orElseThrow();

        // Act
        List<BinaryExpr> expressions =
                staticAnalysisService.extractBinaryExpressions(root);

        // Assert
        assertEquals(1, expressions.size());

        BinaryExpr expression = expressions.get(0);

        assertEquals(BinaryExpr.Operator.DIVIDE,
                expression.getOperator());

        assertEquals("a", expression.getLeft().toString());
        assertEquals("b", expression.getRight().toString());
    }

    // Tests whether nested comparison and logical
    // expressions are correctly extracted from the AST.
    @Test
    void shouldExtractNestedBinaryExpressions() {

        // Arrange
        String code = """
                public boolean hasStock(int stock, int quantity) {
                    return quantity > 0 && stock > quantity;
                }
                """;

        ParseResult<? extends Node> result =
                staticAnalysisService.parseJavaSource(code);

        assertTrue(result.isSuccessful());

        Node root = result.getResult().orElseThrow();

        // Act
        List<BinaryExpr> expressions =
                staticAnalysisService.extractBinaryExpressions(root);

        // Assert
        assertEquals(3, expressions.size());

        assertEquals(BinaryExpr.Operator.AND,
                expressions.get(0).getOperator());

        assertEquals(BinaryExpr.Operator.GREATER,
                expressions.get(1).getOperator());

        assertEquals(BinaryExpr.Operator.GREATER,
                expressions.get(2).getOperator());
    }

    // Tests whether an empty list is returned when the code contains no binary expressions.
    // Operators inside strings and comments are ignored.
    @Test
    void shouldHandleCodeWithoutBinaryExpressions() {

        // Arrange
        String code = """
                public String getMessage() {
                    // Example: a / b
                    return "a + b";
                }
                """;

        ParseResult<? extends Node> result =
                staticAnalysisService.parseJavaSource(code);

        assertTrue(result.isSuccessful());

        Node root = result.getResult().orElseThrow();

        // Act
        List<BinaryExpr> expressions =
                staticAnalysisService.extractBinaryExpressions(root);

        // Assert
        assertTrue(expressions.isEmpty());
    }

    // Tests whether the starting and ending line and column
    // positions of a binary expression are correctly extracted.
    @Test
    void shouldExtractBinaryExpressionSourceRange() {

        // Arrange
        String code = """
                public int divide(int a, int b) {
                    return a / b;
                }
                """;

        ParseResult<? extends Node> result =
                staticAnalysisService.parseJavaSource(code);

        assertTrue(result.isSuccessful());

        Node root = result.getResult().orElseThrow();

        BinaryExpr expression = staticAnalysisService
                .extractBinaryExpressions(root).get(0);

        // Act
        Optional<Range> sourceRange =
                staticAnalysisService.extractSourceRange(expression);

        // Assert
        assertTrue(sourceRange.isPresent());

        Range range = sourceRange.orElseThrow();

        assertEquals(2, range.begin.line);
        assertEquals(12, range.begin.column);

        assertEquals(2, range.end.line);
        assertEquals(16, range.end.column);
    }

    // Tests whether the source range of a method declaration
    // correctly spans from its first line to its closing brace.
    @Test
    void shouldExtractMethodSourceRange() {

        // Arrange
        String code = """
                public int divide(int a, int b) {
                    return a / b;
                }
                """;

        ParseResult<? extends Node> result =
                staticAnalysisService.parseJavaSource(code);

        assertTrue(result.isSuccessful());

        Node root = result.getResult().orElseThrow();

        MethodDeclaration method = staticAnalysisService
                .extractMethods(root).get(0);

        // Act
        Optional<Range> sourceRange =
                staticAnalysisService.extractSourceRange(method);

        // Assert
        assertTrue(sourceRange.isPresent());

        Range range = sourceRange.orElseThrow();

        assertEquals(1, range.begin.line);
        assertEquals(1, range.begin.column);

        assertEquals(3, range.end.line);
        assertEquals(1, range.end.column);
    }

    // Tests whether an empty Optional is returned when
    // an AST node has no associated source position.
    @Test
    void shouldHandleNodeWithoutSourceRange() {

        // Arrange
        MethodDeclaration method = new MethodDeclaration();

        // Act
        Optional<Range> sourceRange =
                staticAnalysisService.extractSourceRange(method);

        // Assert
        assertTrue(sourceRange.isEmpty());
    }

    // Tests whether only division expressions are extracted
    // when the source code contains multiple arithmetic operators.
    @Test
    void shouldExtractOnlyDivisionExpressions() {

        // Arrange
        String code = """
                public int calculate(int a, int b) {
                    int sum = a + b;
                    int difference = a - b;
                    int product = a * b;
                    return sum / difference;
                }
                """;

        ParseResult<? extends Node> result =
                staticAnalysisService.parseJavaSource(code);

        assertTrue(result.isSuccessful());

        Node root = result.getResult().orElseThrow();

        // Act
        List<BinaryExpr> divisions =
                staticAnalysisService.extractDivisionExpressions(root);

        // Assert
        assertEquals(1, divisions.size());

        assertEquals(BinaryExpr.Operator.DIVIDE,
                divisions.get(0).getOperator());

        assertEquals("sum", divisions.get(0).getLeft().toString());
        assertEquals("difference", divisions.get(0).getRight().toString());
    }

    // Tests whether all division expressions are extracted
    // when a method contains multiple division operations.
    @Test
    void shouldExtractMultipleDivisionExpressions() {

        // Arrange
        String code = """
                public int calculate(int a, int b, int c) {
                    int first = a / b;
                    int second = b / c;
                    return first + second;
                }
                """;

        ParseResult<? extends Node> result =
                staticAnalysisService.parseJavaSource(code);

        assertTrue(result.isSuccessful());

        Node root = result.getResult().orElseThrow();

        // Act
        List<BinaryExpr> divisions =
                staticAnalysisService.extractDivisionExpressions(root);

        // Assert
        assertEquals(2, divisions.size());

        assertEquals("b", divisions.get(0).getRight().toString());
        assertEquals("c", divisions.get(1).getRight().toString());
    }

    // Tests whether an empty list is returned when
    // the submitted code contains no division operations.
    @Test
    void shouldHandleCodeWithoutDivisionExpressions() {

        // Arrange
        String code = """
                public int calculate(int a, int b) {
                    return a + b * 2;
                }
                """;

        ParseResult<? extends Node> result =
                staticAnalysisService.parseJavaSource(code);

        assertTrue(result.isSuccessful());

        Node root = result.getResult().orElseThrow();

        // Act
        List<BinaryExpr> divisions =
                staticAnalysisService.extractDivisionExpressions(root);

        // Assert
        assertTrue(divisions.isEmpty());
    }

    // Tests whether division symbols inside comments
    // and string literals are ignored during division detection.
    @Test
    void shouldIgnoreDivisionSymbolsInCommentsAndStrings() {

        // Arrange
        String code = """
                public String getMessage() {
                    // Example of division: a / b
                    return "10 / 0";
                }
                """;

        ParseResult<? extends Node> result =
                staticAnalysisService.parseJavaSource(code);

        assertTrue(result.isSuccessful());

        Node root = result.getResult().orElseThrow();

        // Act
        List<BinaryExpr> divisions =
                staticAnalysisService.extractDivisionExpressions(root);

        // Assert
        assertTrue(divisions.isEmpty());
    }
}