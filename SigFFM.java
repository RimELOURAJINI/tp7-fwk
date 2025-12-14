import java.lang.invoke.MethodHandle;
import java.lang.foreign.*;
import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.ValueLayout;
import java.util.Arrays;

public class SigFFM {
    public static void main(String[] args) throws Throwable {
        System.loadLibrary("sig");

        Linker linker = Linker.nativeLinker();
        SymbolLookup lookup = SymbolLookup.loaderLookup();

        double[] data = {1, 2, 3, 4, 5};
        double[] signal = {1, 2, 3, 4, 5};
        double[] kernel = {1, 1};

        try (Arena arena = Arena.ofConfined()) {

            // --- hyp ---
            MethodHandle mhHyp = linker.downcallHandle(
                lookup.find("hyp").orElseThrow(),
                FunctionDescriptor.of(ValueLayout.JAVA_DOUBLE, ValueLayout.JAVA_DOUBLE, ValueLayout.JAVA_DOUBLE)
            );
            double hypResult = (double) mhHyp.invoke(3.0, 4.0);
            System.out.println("hyp(3,4) = " + hypResult);

            // --- avg ---
            MemorySegment dataSeg = arena.allocate(data.length * ValueLayout.JAVA_DOUBLE.byteSize());
            for (int i = 0; i < data.length; i++)
                dataSeg.setAtIndex(ValueLayout.JAVA_DOUBLE, i, data[i]);

            MethodHandle mhAvg = linker.downcallHandle(
                lookup.find("avg").orElseThrow(),
                FunctionDescriptor.of(ValueLayout.JAVA_DOUBLE, ValueLayout.ADDRESS, ValueLayout.JAVA_INT)
            );
            double avgResult = (double) mhAvg.invoke(dataSeg, data.length);
            System.out.println("avg = " + avgResult);

            // --- var ---
            MethodHandle mhVar = linker.downcallHandle(
                lookup.find("var").orElseThrow(),
                FunctionDescriptor.of(ValueLayout.JAVA_DOUBLE, ValueLayout.ADDRESS, ValueLayout.JAVA_INT)
            );
            double varResult = (double) mhVar.invoke(dataSeg, data.length);
            System.out.println("var = " + varResult);

            // --- convolve ---
            MemorySegment signalSeg = arena.allocate(signal.length * ValueLayout.JAVA_DOUBLE.byteSize());
            MemorySegment kernelSeg = arena.allocate(kernel.length * ValueLayout.JAVA_DOUBLE.byteSize());
            MemorySegment outSeg = arena.allocate(signal.length * ValueLayout.JAVA_DOUBLE.byteSize());

            for (int i = 0; i < signal.length; i++)
                signalSeg.setAtIndex(ValueLayout.JAVA_DOUBLE, i, signal[i]);
            for (int i = 0; i < kernel.length; i++)
                kernelSeg.setAtIndex(ValueLayout.JAVA_DOUBLE, i, kernel[i]);

            MethodHandle mhConvolve = linker.downcallHandle(
                lookup.find("convolve").orElseThrow(),
                FunctionDescriptor.ofVoid(
                    ValueLayout.ADDRESS, ValueLayout.JAVA_INT,
                    ValueLayout.ADDRESS, ValueLayout.JAVA_INT,
                    ValueLayout.ADDRESS
                )
            );

            mhConvolve.invoke(signalSeg, signal.length, kernelSeg, kernel.length, outSeg);

            // Récupérer le résultat
            double[] convResult = new double[signal.length];
            for (int i = 0; i < signal.length; i++)
                convResult[i] = outSeg.getAtIndex(ValueLayout.JAVA_DOUBLE, i);

            System.out.println("convolve = " + Arrays.toString(convResult));
        }
    }
}

