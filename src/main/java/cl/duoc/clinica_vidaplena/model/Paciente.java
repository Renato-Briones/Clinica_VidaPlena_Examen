package cl.duoc.clinica_vidaplena.model;

public abstract class Paciente {

    private String codigoFicha;
    private String nombrePaciente;
    private String apellidoPaciente;
    private int anioNacimiento;
    private double pesoKg;
    private String tipoAtencion; // Consulta, Procedimiento o Cirugía
    private String estadoAtencion;
    private String nomResponsable;
    private String apeResponsable;
    private String rutResponsable;
    private int telefonoResponsable;


    protected Paciente(String nombrePaciente, String apellidoPaciente, int anioNacimiento, double pesoKg, String tipoAtencion) {
        setNombrePaciente(nombrePaciente);
        setApellidoPaciente(apellidoPaciente);
        setAnioNacimiento(anioNacimiento);
        setPesoKg(pesoKg);
        setTipoAtencion(tipoAtencion);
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

    public String getTipoAtencion() {
        return tipoAtencion;
    }

    public void setTipoAtencion(String tipoAtencion) {
        if (tipoAtencion == null || tipoAtencion.isBlank()) {
            throw new IllegalArgumentException("El tipo de atención no puede estar vacío.");
        }
        String tipo = tipoAtencion.trim().toLowerCase();
        if (!tipo.equals("consulta") && !tipo.equals("procedimiento") && !tipo.equals("cirugia") && !tipo.equals("cirugía")) {
            throw new IllegalArgumentException("El tipo de atención debe ser Consulta, Procedimiento o Cirugía.");
        }
        this.tipoAtencion = tipoAtencion.trim();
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
    protected double aplicarMultiplicadorAtencion(double subtotal) {
        String tipo = tipoAtencion.toLowerCase();
        if (tipo.equals("procedimiento")) {
            return subtotal * 2.0;
        } else if (tipo.equals("cirugia") || tipo.equals("cirugía")) {
            return subtotal * 2.5;
        }
        return subtotal;
    }

    public String getNomResponsable() {
        return nomResponsable;
    }

    public void setNomResponsable(String nomResponsable) {
        if (nomResponsable == null || nomResponsable.isBlank()) {
            throw new IllegalArgumentException("El nombre del responsable no puede estar vacío.");
        }
        this.nomResponsable = nomResponsable;
    }

    public String getApeResponsable() {
        return apeResponsable;
    }

    public void setApeResponsable(String apeResponsable) {
        if (nomResponsable == null || nomResponsable.isBlank()) {
            throw new IllegalArgumentException("El apellido del responsable no puede estar vacío.");
        }
        this.apeResponsable = apeResponsable;
    }

    public String getRutResponsable() {
        return rutResponsable;
    }

    public void setRutResponsable(String rutResponsable) {
        if (nomResponsable == null || nomResponsable.isBlank()) {
            throw new IllegalArgumentException("El rut del responsable no puede estar vacío.");
        }
        this.rutResponsable = rutResponsable;
    }

    public int getTelefonoResponsable() {
        return telefonoResponsable;
    }

    public void setTelefonoResponsable(int telefonoResponsable) {
        if (String.valueOf(telefonoResponsable).length() > 9) {
            throw new IllegalArgumentException("El teléfono debe tener 9 dígitos.");
        }
        this.telefonoResponsable = telefonoResponsable;
    }

    public abstract String getPrevision();

    public abstract double calcularCostoEstimado();
}