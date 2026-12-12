package cl.duoc.clinica_vidaplena.model;

public class Fonasa extends Paciente implements Hospitalizable {

    public static final String PREVISION = "Fonasa";
    private static final double TARIFA_BASE = 45000.0;

    private String tramoFonasa; // Ej: A, B, C, D
    private int diasHospitalizacion;
    private String nivelUrgencia; // Baja, Media o Alta
    private boolean hospitalizado;

    public Fonasa(String nombrePaciente, String apellidoPaciente, int anioNacimiento, double pesoKg,
                  String tipoAtencion, String tramoFonasa, int diasHospitalizacion, String nivelUrgencia, boolean hospitalizado, String nomResponsable, String rutResponsable, int telefonoResponsable) {
        super(nombrePaciente, apellidoPaciente, anioNacimiento, pesoKg, tipoAtencion);
        setTramoFonasa(tramoFonasa);
        setDiasHospitalizacion(diasHospitalizacion);
        setNivelUrgencia(nivelUrgencia);
        this.hospitalizado = hospitalizado;
        setNomResponsable(nomResponsable);
        setRutResponsable(rutResponsable);
        setTelefonoResponsable(telefonoResponsable);
    }

    public String getTramoFonasa() {
        return tramoFonasa;
    }

    public void setTramoFonasa(String tramoFonasa) {
        if (tramoFonasa == null || tramoFonasa.isBlank()) {
            throw new IllegalArgumentException("El tramo de Fonasa no puede estar vacío.");
        }
        this.tramoFonasa = tramoFonasa.trim().toUpperCase();
    }

    public int getDiasHospitalizacion() {
        return diasHospitalizacion;
    }

    public void setDiasHospitalizacion(int diasHospitalizacion) {
        if (diasHospitalizacion < 0 || diasHospitalizacion > 30) {
            throw new IllegalArgumentException("Los días de hospitalización deben estar entre 0 y 30.");
        }
        this.diasHospitalizacion = diasHospitalizacion;
    }

    public String getNivelUrgencia() {
        return nivelUrgencia;
    }

    public void setNivelUrgencia(String nivelUrgencia) {
        if (nivelUrgencia == null || nivelUrgencia.isBlank()) {
            throw new IllegalArgumentException("El nivel de urgencia no puede estar vacío.");
        }
        String urgencia = nivelUrgencia.trim().toLowerCase();
        if (!urgencia.equals("baja") && !urgencia.equals("media") && !urgencia.equals("alta")) {
            throw new IllegalArgumentException("El nivel de urgencia debe ser Baja, Media o Alta.");
        }
        this.nivelUrgencia = nivelUrgencia.trim();
    }

    @Override
    public boolean isHospitalizado() {
        return hospitalizado;
    }

    @Override
    public void setHospitalizado(boolean hospitalizado) {
        this.hospitalizado = hospitalizado;
    }

    @Override
    public String getPrevision() {
        return PREVISION;
    }

    @Override
    public double calcularCostoEstimado() {
        double subtotal = TARIFA_BASE; // Sin ajuste adicional por Fonasa
        return aplicarMultiplicadorAtencion(subtotal);
    }
}