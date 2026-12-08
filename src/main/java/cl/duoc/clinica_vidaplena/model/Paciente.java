package cl.duoc.clinica_vidaplena.model;

public abstract class Paciente {

    private String codigoFicha;
    private String nombrePaciente;
    private String apellidoPaciente;
    private int anioNacimiento;
    private double pesoKg;
    private String prevision;
    private String estadoAtencion;

    protected Paciente(String nombrePaciente, String apellidoPaciente, int anioNacimiento, double pesoKg, String prevision) {
        setNombrePaciente(nombrePaciente);
        setApellidoPaciente(apellidoPaciente);
        setAnioNacimiento(anioNacimiento);
        setPesoKg(pesoKg);
        setPrevision(prevision);
        this.estadoAtencion = "Admitido";
    }

    public String getCodigoFicha() {
        return codigoFicha;
    }

    public void setCodigoFicha(String codigoFicha) {
        if (codigoFicha == null || codigoFicha.isBlank()) {
            throw new IllegalArgumentException("El código de ficha clínica no puede estar vacío.");
        }
        this.codigoFicha = codigoFicha.trim().toUpperCase();
    }

    public String getNombrePaciente() {
        return nombrePaciente;
    }

    public void setNombrePaciente(String nombrePaciente) {
        if (nombrePaciente == null || nombrePaciente.isBlank()) {
            throw new IllegalArgumentException("El nombre del paciente no puede estar vacío.");
        }
        this.nombrePaciente = nombrePaciente.trim();
    }

    public String getApellidoPaciente() {
        return apellidoPaciente;
    }

    public void setApellidoPaciente(String apellidoPaciente) {
        if (apellidoPaciente == null || apellidoPaciente.isBlank()) {
            throw new IllegalArgumentException("El apellido del paciente no puede estar vacío.");
        }
        this.apellidoPaciente = apellidoPaciente.trim();
    }

    public String getNombreCompletoPaciente() {
        return nombrePaciente + " " + apellidoPaciente;
    }

    public int getAnioNacimiento() {
        return anioNacimiento;
    }

    public void setAnioNacimiento(int anioNacimiento) {
        if (anioNacimiento < 1920 || anioNacimiento > 2026) {
            throw new IllegalArgumentException("El año de nacimiento debe estar entre 1920 y 2026.");
        }
        this.anioNacimiento = anioNacimiento;
    }

    public double getPesoKg() {
        return pesoKg;
    }

    public void setPesoKg(double pesoKg) {
        if (pesoKg < 0) {
            throw new IllegalArgumentException("El peso en kilogramos no puede ser negativo.");
        }
        this.pesoKg = pesoKg;
    }

    public String getPrevision() {
        return prevision;
    }

    public void setPrevision(String prevision) {
        if (prevision == null || prevision.isBlank()) {
            throw new IllegalArgumentException("La previsión de salud no puede estar vacía.");
        }
        String tipo = prevision.trim().toLowerCase();
        if (!tipo.equals("fonasa") && !tipo.equals("isapre") && !tipo.equals("particular")) {
            throw new IllegalArgumentException("La previsión debe ser Fonasa, Isapre o Particular.");
        }
        this.prevision = prevision.trim();
    }

    public String getEstadoAtencion() {
        return estadoAtencion;
    }

    public void setEstadoAtencion(String estadoAtencion) {
        if (estadoAtencion == null || estadoAtencion.isBlank()) {
            throw new IllegalArgumentException("El estado de la atención no puede estar vacío.");
        }
        this.estadoAtencion = estadoAtencion.trim();
    }

    protected double calcularTarifaBaseConPrevision() {
        double tarifaBase = 45000.0;
        String tipoPrevision = prevision.toLowerCase();

        if (tipoPrevision.equals("isapre")) {
            tarifaBase += 12000.0;
        } else if (tipoPrevision.equals("particular")) {
            tarifaBase -= 10000.0;
        }
        return tarifaBase;
    }

    public abstract String getModalidadAtencion();

    public abstract double calcularCostoEstimado();
}

