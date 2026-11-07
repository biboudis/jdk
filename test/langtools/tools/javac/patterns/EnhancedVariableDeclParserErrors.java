/*
 * @test /nodynamiccopyright/
 * @bug 8372170
 * @summary Check syntax and nested record pattern annotation errors in declarations
 * @enablePreview
 * @compile/fail/ref=EnhancedVariableDeclParserErrors.out -XDrawDiagnostics -XDshould-stop.at=PARSE EnhancedVariableDeclParserErrors.java
 */

import java.lang.annotation.ElementType;
import java.lang.annotation.Target;
import java.util.List;

class EnhancedVariableDeclParserErrors {
    static void expression_form_error(Point point) {
        Point point2;
        Point p3 = (point2 = point);                 // allowed as assignment op treated as an expression statement
        Point p4 = (Point p2 = point);               // a declaration without a record pattern is not an expression
        Point p5 = (Point(int x, int y) = point);    // a declaration with a record pattern is not an expression
    }

    static void unbraced_if_else_error(Point point, boolean cond) {
        if (cond)
            Point(var x1, var y1) = point;
        else
            Point(var x2, var y2) = point;
    }

    static void unbraced_for_error(Point point) {
        for (int i = 0; i < 1; i++)
            Point(var x, var y) = point;
    }

    static void unbraced_enhanced_for_error(Point point) {
        for (Point current : new Point[] { point })
            Point(var x, var y) = current;
    }

    static void unbraced_while_error(Point point, boolean cond) {
        while (cond)
            Point(var x, var y) = point;
    }

    static void unbraced_do_error(Point point, boolean cond) {
        do
            Point(var x, var y) = point;
        while (cond);
    }

    static void labeled_error(Point point) {
        label:
            Point(var x, var y) = point;
    }

    static void finalModifier(Point point) {
        final Point(var x, var y) = point;
    }

    static void annotatedFinalModifier(Point point) {
        @SuppressWarnings("unchecked") final Point(var x, var y) = point;
    }

    static void finalModifierInEnhancedFor(List<Point> rows) {
        for (final Point(var x, var y) : rows) {}
    }

    static void annotatedFinalModifierInEnhancedFor(List<Point> rows) {
        for (@SuppressWarnings("unchecked") final Point(var x, var y) : rows) {}
    }

    record Point(Integer x, Integer y) {}
    record R(String value) {}
    static R staticField;
    public R publicField;
    final R finalField = null;
    @Deprecated R annotatedField;

    @Target(ElementType.LOCAL_VARIABLE)
    @interface Local {}
    @Target(ElementType.TYPE_USE)
    @interface Use {}

    record Box<T>(T value) {}

    void nestedRecordDeclarationAnnotation(Box<Box<String>> rhs) {
        Box<Box<String>>(@Local Box(var value)) = rhs;
    }

    void nestedRecordTypeArgumentAnnotation(Box<Box<String>> rhs) {
        Box<Box<String>>(Box<@Use String>(var value)) = rhs;
    }

    void nestedRecordDeclarationAnnotationInEnhancedFor(List<Box<Box<String>>> rows) {
        for (Box<Box<String>>(@Local Box(var value)) : rows) {}
    }

    void nestedRecordTypeArgumentAnnotationInEnhancedFor(List<Box<Box<String>>> rows) {
        for (Box<Box<String>>(Box<@Use String>(var value)) : rows) {}
    }

    void staticAndPublicModifiers(R r) {
        static R(String staticValue) = r;
        public R(String publicValue) = r;
    }
}
