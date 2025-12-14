import java.lang.foreign.*;
import java.lang.invoke.MethodHandle;
import java.util.Arrays;

public class ModuleFFM {
    public static void main(String[] args) throws Throwable {
        System.loadLibrary("module");
        Linker linker = Linker.nativeLinker();
        SymbolLookup lookup = SymbolLookup.loaderLookup();

        double[] data = {1,2,3,4,5};
        double[] out = new double[data.length];

        try (Arena arena = Arena.ofConfined()) {
            // Allocation
            MemorySegment dataSeg = arena.allocate(data.length * ValueLayout.JAVA_DOUBLE.byteSize());
            for (int i = 0; i < data.length; i++) dataSeg.setAtIndex(ValueLayout.JAVA_DOUBLE, i, data[i]);

            MemorySegment outSeg = arena.allocate(data.length * ValueLayout.JAVA_DOUBLE.byteSize());

            // Convolution example
            double[] kernel = {1,1};
            MemorySegment kernelSeg = arena.allocate(kernel.length * ValueLayout.JAVA_DOUBLE.byteSize());
            for(int i = 0; i < kernel.length; i++) kernelSeg.setAtIndex(ValueLayout.JAVA_DOUBLE, i, kernel[i]);

            MethodHandle mhConv = linker.downcallHandle(
                lookup.find("convolve").orElseThrow(),
                FunctionDescriptor.ofVoid(
                    ValueLayout.ADDRESS, ValueLayout.JAVA_INT,
                    ValueLayout.ADDRESS, ValueLayout.JAVA_INT,
                    ValueLayout.ADDRESS
                )
            );

            mhConv.invoke(dataSeg, data.length, kernelSeg, kernel.length, outSeg);

            for(int i=0; i<data.length; i++) out[i] = outSeg.getAtIndex(ValueLayout.JAVA_DOUBLE, i);

            System.out.println("Convolve result = " + Arrays.toString(out));
        }
    }
}

