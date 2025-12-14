public class ModuleJNI {
    static { System.loadLibrary("module"); }

    public static native double avg(double[] data);
    public static native double var(double[] data);
    public static native double median(double[] data);
    public static native void convolve(double[] signal, double[] kernel, double[] out);
    public static native void moving_average(double[] signal, int window, double[] out);
    public static native double distance(double x1, double y1, double x2, double y2);
    public static native double angle(double x1, double y1, double x2, double y2);
    public static native double dot(double[] v1, double[] v2);
}

