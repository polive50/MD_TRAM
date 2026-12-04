package org.madrid.saii.lib.dto;

import java.io.Serializable;

import lombok.Getter;
import lombok.Setter;

/**
 * DTO para los expedientes incluidos en la resolución de concesión.
 */
@Getter
@Setter
public class ResolucionConcesionDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * Identificador del expediente.
     */
    private Integer idExpediente;

    /**
     * Línea de ayuda de la convocatoria.
     */
    private String linea;

    /**
     * Nombre o razón social de la empresa.
     */
    private String nombreEmpresa;

    /**
     * Número de expediente.
     */
    private String numeroExpediente;
    
    private String estadoExpediente;

    /**
     * NIF de la empresa.
     */
    private String nif;

    /** VMM 01/12/26 MD-3320: descripcion del estado de concesion (ID_ESTADO_CONCESION) */
    private String estadoConcesion;

    /**
     * Constructor.
     */
    public ResolucionConcesionDTO() {
        super();
    }

    /** VMM 01/12/26 MD-3320: constructor con el estado de concesion */
    public ResolucionConcesionDTO(Integer idExpediente, String linea, String nombreEmpresa,
            String numeroExpediente, String estadoExpediente, String nif, String estadoConcesion) {
        this(idExpediente, linea, nombreEmpresa, numeroExpediente, estadoExpediente, nif);
        this.estadoConcesion = estadoConcesion;
    }

    public ResolucionConcesionDTO(Integer idExpediente, String linea, String nombreEmpresa,
            String numeroExpediente, String estadoExpediente, String nif) {
        this(linea, nombreEmpresa, numeroExpediente, estadoExpediente, nif);
        this.idExpediente = idExpediente;
    }

    /**
     * Constructor con los datos mostrados en el listado.
     *
     * @param linea línea de ayuda
     * @param nombreEmpresa nombre o razón social
     * @param numeroExpediente número de expediente
     * @param estadoExpediente descripción del estado
     * @param nif NIF de la empresa
     */
    public ResolucionConcesionDTO(String linea, String nombreEmpresa,
            String numeroExpediente, String estadoExpediente, String nif) {
        this.linea = linea;
        this.nombreEmpresa = nombreEmpresa;
        this.numeroExpediente = numeroExpediente;
        this.estadoExpediente = estadoExpediente;
        this.nif = nif;
    }
}
