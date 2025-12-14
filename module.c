#include <math.h>
#include <stdlib.h>

// --- Statistiques ---
double avg(double* data, int n) {
    double s = 0;
    for(int i = 0; i < n; i++) s += data[i];
    return s / n;
}

double var(double* data, int n) {
    double m = avg(data, n);
    double s = 0;
    for(int i = 0; i < n; i++) {
        double d = data[i] - m;
        s += d*d;
    }
    return s / n;
}

double median(double* data, int n) {
    double* copy = malloc(n * sizeof(double));
    for(int i = 0; i < n; i++) copy[i] = data[i];
    for(int i = 0; i < n-1; i++)
        for(int j = i+1; j < n; j++)
            if(copy[i] > copy[j]){
                double tmp = copy[i];
                copy[i] = copy[j];
                copy[j] = tmp;
            }
    double med = (n % 2 == 0) ? (copy[n/2 - 1] + copy[n/2])/2.0 : copy[n/2];
    free(copy);
    return med;
}

// --- Filtrage ---
void convolve(double* signal, int n, double* kernel, int k, double* out) {
    for(int i = 0; i < n; i++) {
        double s = 0;
        for(int j = 0; j < k; j++) {
            int idx = i - j;
            if(idx >= 0) s += signal[idx] * kernel[j];
        }
        out[i] = s;
    }
}

// Filtre moyenneur (kernel simple)
void moving_average(double* signal, int n, int window, double* out) {
    double kernel[window];
    for(int i = 0; i < window; i++) kernel[i] = 1.0/window;
    convolve(signal, n, kernel, window, out);
}

// --- Géométrie ---
double distance(double x1, double y1, double x2, double y2) {
    return sqrt((x2-x1)*(x2-x1) + (y2-y1)*(y2-y1));
}

double angle(double x1, double y1, double x2, double y2) {
    return atan2(y2 - y1, x2 - x1);
}

double dot(double* v1, double* v2, int n) {
    double s = 0;
    for(int i = 0; i < n; i++) s += v1[i]*v2[i];
    return s;
}

