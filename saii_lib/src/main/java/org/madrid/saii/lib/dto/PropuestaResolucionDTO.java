package org.madrid.saii.lib.dto;
import java.io.Serializable;

import lombok.Getter;
import lombok.Setter;

/**
 * DTO para los expedientes incluidos en la propuesta de resolución
 *
 * @author Madrid Digital
 * @version 1.0.0
 */
@Getter
@Setter
public class PropuestaResolucionDTO implements Serializable {
    
 // ////////////////////////////////////////////////////////
    // /////////////////////////////// CONSTRUCTOR
    // ////////////////////////////////////////////////////////
    /**
     * Constructor
     */
    public PropuestaResolucionDTO() {
        super();
    }
    
    // ////////////////////////////////////////////////////////
    // /////////////////////////////// ATRIBUTOS
    // ////////////////////////////////////////////////////////
    /**
     * serial version UID
     */
    private static final long serialVersionUID = 1L;
    
    /** Identificador del expediente. */
    private Integer idExpediente;

    /** Línea de ayuda de la convocatoria. */
    private String linea;

    /** Nombre o razón social de la empresa. */
    private String nombreEmpresa;

    /** Número de expediente. */
    private String numeroExpediente;
    
    /** Estado del expediente. */
    private String estadoExpediente;

    /** NIF de la empresa. */
    private String nif;

    /** Código del requisito que no cumple. */
    private String codigoMotivo;
    
    private Integer idEstado;
    
    private Double ayudaConcedida;

    /**
     * Constructor con los datos mostrados en el listado.
     *
     * @param idExpediente identificador del expediente
     * @param linea línea de ayuda
     * @param nombreEmpresa nombre o razón social
     * @param numeroExpediente número de expediente
     * @param estadoExpediente estado del expediente
     * @param nif NIF de la empresa
     * @param codigoMotivo código del requisito incumplido
     */
    public PropuestaResolucionDTO(Integer idExpediente, String linea,
            String nombreEmpresa, String numeroExpediente, String estadoExpediente, String nif,
            String codigoMotivo) {
        this.idExpediente = idExpediente;
        this.linea = linea;
        this.nombreEmpresa = nombreEmpresa;
        this.numeroExpediente = numeroExpediente;
        this.estadoExpediente = estadoExpediente;
        this.nif = nif;
        this.codigoMotivo = codigoMotivo;
    }
    
    public PropuestaResolucionDTO(Integer idExpediente, String linea,
            String nombreEmpresa, String numeroExpediente, String estadoExpediente, String nif) {
        this.idExpediente = idExpediente;
        this.linea = linea;
        this.nombreEmpresa = nombreEmpresa;
        this.numeroExpediente = numeroExpediente;
        this.estadoExpediente = estadoExpediente;
        this.nif = nif;
    }

    public PropuestaResolucionDTO(Integer idExpediente, String linea,
            String nombreEmpresa, String numeroExpediente, String estadoExpediente, String nif,
            Integer idEstado) {
        this.idExpediente = idExpediente;
        this.linea = linea;
        this.nombreEmpresa = nombreEmpresa;
        this.numeroExpediente = numeroExpediente;
        this.estadoExpediente = estadoExpediente;
        this.nif = nif;
        this.idEstado = idEstado;
    }

}
