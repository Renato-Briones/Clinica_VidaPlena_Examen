package cl.duoc.clinica_vidaplena.model;

public class Isapre extends Paciente implements Hospitalizable {

    public static final String PREVISION = "Isapre";
    private static final double TARIFA_BASE = 45000.0;
    private static final double RECARGO_ISAPRE = 12000.0;

    private String nombreIsapre; // Ej: Colmena, Consalud, Banmédica
    private int diasHospitalizacion;
    private String nivelUrgencia;
    private boolean hospitalizado;

    public Isapre(String nombrePaciente, String apellidoPaciente, int anioNacimiento, double pesoKg,
                  String tipoAtencion, String nombreIsapre, int diasHospitalizacion, String nivelUrgencia, boolean hospitalizado, String nomResponsable, String rutResponsable, int telefonoResponsable) {
        super(nombrePaciente, apellidoPaciente, anioNacimiento, pesoKg, tipoAtencion);
        setNombreIsapre(nombreIsapre);
        setDiasHospitalizacion(diasHospitalizacion);
        setNivelUrgencia(nivelUrgencia);
        this.hospitalizado = hospitalizado;
        setNomResponsable(nomResponsable);
        setRutResponsable(rutResponsable);
        setTelefonoResponsable(telefonoResponsable);
    }

    public String getNombreIsapre() {
        return nombreIsapre;
    }

    public void setNombreIsapre(String nombreIsapre) {
        if (nombreIsapre == null || nombreIsapre.isBlank()) {
            throw new IllegalArgumentException("El nombre de la Isapre no puede estar vacío.");
        }
        this.nombreIsapre = nombreIsapre.trim();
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
        double subtotal = TARIFA_BASE + RECARGO_ISAPRE;
        return aplicarMultiplicadorAtencion(subtotal);
    }
}