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
 * @summary Test that vectorized Math.fma with a negated multiplicand preserves signed zero
 * @requires vm.compiler2.enabled
 * @run main/othervm -Xbatch -XX:-TieredCompilation -XX:+UseSuperWord compiler.vectorization.TestVectorFmaSignedZero
 */

package compiler.vectorization;

public class TestVectorFmaSignedZero {
    private static final int SIZE = 1024;

    private static final float[] fa = new float[SIZE];
    private static final float[] fb = new float[SIZE];
    private static final float[] fcNegB = new float[SIZE];
    private static final float[] fcNegBoth = new float[SIZE];
    private static final float[] fres = new float[SIZE];

    private static final double[] da = new double[SIZE];
    private static final double[] db = new double[SIZE];
    private static final double[] dcNegB = new double[SIZE];
    private static final double[] dcNegBoth = new double[SIZE];
    private static final double[] dres = new double[SIZE];

    private static void testFloatNegB() {
        for (int i = 0; i < SIZE; i++) {
            fres[i] = Math.fma(fa[i], -fb[i], fcNegB[i]);
        }
    }

    private static void testFloatNegBoth() {
        for (int i = 0; i < SIZE; i++) {
            fres[i] = Math.fma(-fa[i], fb[i], -fcNegBoth[i]);
        }
    }

    private static void testDoubleNegB() {
        for (int i = 0; i < SIZE; i++) {
            dres[i] = Math.fma(da[i], -db[i], dcNegB[i]);
        }
    }

    private static void testDoubleNegBoth() {
        for (int i = 0; i < SIZE; i++) {
            dres[i] = Math.fma(-da[i], db[i], -dcNegBoth[i]);
        }
    }

    private static void checkFloat(String name) {
        for (int i = 0; i < SIZE; i++) {
            if (Float.floatToRawIntBits(fres[i]) != Float.floatToRawIntBits(0.0f)) {
                throw new RuntimeException(name + " failed at index " + i +
                                           ": expected +0.0f, got " + fres[i] +
                                           " (bits: " + Integer.toHexString(Float.floatToRawIntBits(fres[i])) + ")");
            }
        }
    }

    private static void checkDouble(String name) {
        for (int i = 0; i < SIZE; i++) {
            if (Double.doubleToRawLongBits(dres[i]) != Double.doubleToRawLongBits(0.0d)) {
                throw new RuntimeException(name + " failed at index " + i +
                                           ": expected +0.0, got " + dres[i] +
                                           " (bits: " + Long.toHexString(Double.doubleToRawLongBits(dres[i])) + ")");
            }
        }
    }

    public static void main(String[] args) {
        for (int i = 0; i < SIZE; i++) {
            // Small integers are exactly representable in both float and double.
            int x = (i % 8) + 1;
            int y = ((i * 3) % 9) + 1;

            fa[i] = x;
            fb[i] = y;
            fcNegB[i] = x * y;      // fma(x, -y, x*y) == +0.0
            fcNegBoth[i] = -x * y;  // fma(-x, y, -(-x*y)) == +0.0

            da[i] = x;
            db[i] = y;
            dcNegB[i] = x * y;
            dcNegBoth[i] = -x * y;
        }

        // Warm up so that the loops are C2-compiled and vectorized.
        for (int i = 0; i < 20_000; i++) {
            testFloatNegB();
            testFloatNegBoth();
            testDoubleNegB();
            testDoubleNegBoth();
        }

        testFloatNegB();
        checkFloat("Float fma(a, -b, c)");
        testFloatNegBoth();
        checkFloat("Float fma(-a, b, -c)");
        testDoubleNegB();
        checkDouble("Double fma(a, -b, c)");
        testDoubleNegBoth();
        checkDouble("Double fma(-a, b, -c)");
    }
}
