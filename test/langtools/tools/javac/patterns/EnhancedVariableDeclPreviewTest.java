/*
 * Copyright (c) 2026, Oracle and/or its affiliates. All rights reserved.
 * DO NOT ALTER OR REMOVE COPYRIGHT NOTICES OR THIS FILE HEADER.
 *
 * This code is free software; you can redistribute it and/or modify it
 * under the terms of the GNU General Public License version 2 only, as
 * published by the Free Software Foundation.
 *
 * This code is distributed in the hope that it will be useful, but WITHOUT
 * ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or
 * FITNESS FOR A PARTICULAR PURPOSE.  See the GNU General Public License
 * version 2 for more details (a copy is included in the LICENSE file that
 * accompanied this code).
 *
 * You should have received a copy of the GNU General Public License version
 * 2 along with this work; if not, write to the Free Software Foundation,
 * Inc., 51 Franklin St, Fifth Floor, Boston, MA 02110-1301 USA.
 *
 * Please contact Oracle, 500 Oracle Parkway, Redwood Shores, CA 94065 USA
 * or visit www.oracle.com if you need additional information or have any
 * questions.
 */

/*
 * @test
 * @bug 8372170
 * @summary Check declarations with a record pattern require preview
 * @library /tools/lib
 * @modules jdk.compiler/com.sun.tools.javac.api
 *          jdk.compiler/com.sun.tools.javac.main
 * @build toolbox.ToolBox toolbox.JavacTask
 * @run main EnhancedVariableDeclPreviewTest
 */

import java.util.List;

import toolbox.JavacTask;
import toolbox.Task.Expect;
import toolbox.Task.OutputKind;
import toolbox.TestRunner;
import toolbox.ToolBox;

public class EnhancedVariableDeclPreviewTest extends TestRunner {
    private final ToolBox tb = new ToolBox();

    public static void main(String... args) throws Exception {
        new EnhancedVariableDeclPreviewTest().runTests();
    }

    EnhancedVariableDeclPreviewTest() {
        super(System.err);
    }

    @Test
    public void testStatement() throws Exception {
        checkPreviewDisabled("Box<String>(var value) = rows.getFirst();", 9);
    }

    @Test
    public void testEnhancedFor() throws Exception {
        checkPreviewDisabled("for (Box<String>(var value) : rows) {}", 14);
    }

    private void checkPreviewDisabled(String declaration, int column) throws Exception {
        String source = """
                class Test {
                    record Box<T>(T value) {}
                    void test(java.util.List<Box<String>> rows) {
                        %s
                    }
                }
                """.formatted(declaration);
        List<String> actual = new JavacTask(tb)
                .options("-XDrawDiagnostics")
                .sources(source)
                .run(Expect.FAIL)
                .getOutputLines(OutputKind.DIRECT);
        List<String> expected = List.of(
                "Test.java:4:" + column + ": compiler.err.preview.feature.disabled.plural: " +
                "(compiler.misc.feature.enhanced.variable.decls)",
                "1 error");
        if (!actual.equals(expected)) {
            throw new AssertionError("Expected: " + expected + ", actual: " + actual);
        }
    }
}
