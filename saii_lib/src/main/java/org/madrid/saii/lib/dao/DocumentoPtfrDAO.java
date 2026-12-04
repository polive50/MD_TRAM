
package org.madrid.saii.lib.dao;

import java.util.List;

import org.madrid.saii.lib.domain.DocumentoPtfr;
import org.madrid.saii.lib.dto.DocumentoPtfrDTO;

/**
 * Interfaz para el DAO de la clase de dominio DocumentoPtfr
 *
 * @author everis
 */
public interface DocumentoPtfrDAO extends BaseDAO<DocumentoPtfr, Integer> {

    List<DocumentoPtfrDTO> obtenerListaHistoricoNotif(Integer idExpediente);
    
    /**
     * 
     * @param idExpediente
     * @param lstTramites
     * @return
     */
    List<DocumentoPtfrDTO> obtenerPorExpedienteYTramites(Integer idExpediente, List<Integer> lstTramites);
    
    
    /**
     * 
     * @param idExpediente
     * @param tramite
     * @param idModificacion
     * @return
     */
    public List<DocumentoPtfrDTO> obtenerPorExpedienteModifPresupPlazosTramites(Integer idExpediente, Integer tramite, Integer idModificacion);
    
    /**
     * Obtiene las constantes de los trámites con peticiones activas de la convocatoria,
     * sin depender del estado actual de sus expedientes.
     */
    List<Integer> obtenerTramitesResolucionEnviados(Integer idConvocatoria,
            List<Integer> tramites);

    /**
     * VMM 30/11/26 MD-3321: indica si la convocatoria tiene algun envio activo (sin baja) del tramite
     * indicado que sea peticion padre (ID_DOC_PTFR_PADRE = 0).
     */
    boolean existeEnvioPadreTramiteConvocatoria(Integer idConvocatoria, Integer nmTramite);

    /**
     * VMM 01/12/26 MD-3320: indica si la convocatoria tiene algun envio activo (sin baja) del tramite
     * indicado, sea padre o no.
     */
    boolean existeEnvioTramiteConvocatoria(Integer idConvocatoria, Integer nmTramite);
}
