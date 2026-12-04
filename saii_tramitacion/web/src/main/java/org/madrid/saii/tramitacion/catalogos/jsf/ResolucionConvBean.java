package org.madrid.saii.tramitacion.catalogos.jsf;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import javax.faces.component.UIInput;
import javax.faces.context.FacesContext;
import javax.faces.event.AjaxBehaviorEvent;

import org.apache.commons.io.FilenameUtils;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.hssf.usermodel.HSSFCell;
import org.apache.poi.hssf.usermodel.HSSFCellStyle;
import org.apache.poi.hssf.usermodel.HSSFFont;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.DataValidation;
import org.apache.poi.ss.usermodel.DataValidationConstraint;
import org.apache.poi.ss.usermodel.DataValidationHelper;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.util.CellRangeAddressList;
import org.apache.poi.hssf.usermodel.HSSFRow;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.madrid.core.fica.FicaFichero;
import org.madrid.core.fica.FicaMetadatos;
import org.madrid.saii.lib.dao.ConvocatoriaDAO;
import org.madrid.saii.lib.dao.ExpedienteDAO;
import org.madrid.saii.lib.domain.Convocatoria;
import org.madrid.saii.lib.domain.Expediente;
import org.madrid.saii.lib.dto.CatalogosValoresDTO;
import org.madrid.saii.lib.dto.ComisionImportesDTO;
import org.madrid.saii.lib.dto.ComisionSeleccionDTO;
import org.madrid.saii.lib.dto.ConvocatoriaActDTO;
import org.madrid.saii.lib.dto.ConvocatoriaDTO;
import org.madrid.saii.lib.dto.ConvocatoriaGestorDTO;
import org.madrid.saii.lib.dto.DocumentoPtfrDTO;
import org.madrid.saii.lib.dto.ExpedienteDTO;
import org.madrid.saii.lib.dto.ExpedienteDocDTO;
import org.madrid.saii.lib.dto.ImpresoDTO;
import org.madrid.saii.lib.dto.PropuestaResolucionDTO;
import org.madrid.saii.lib.dto.ResolucionConcesionDTO;
import org.madrid.saii.lib.dto.ResolucionExclusionDesistimientoDTO;
import org.madrid.saii.lib.dto.SolicitudDTO;
import org.madrid.saii.lib.services.CatalogosValoresService;
import org.madrid.saii.lib.services.ConvocatoriaActService;
import org.madrid.saii.lib.services.ConvocatoriaService;
import org.madrid.saii.lib.services.DocumentoPtfrService;
import org.madrid.saii.lib.services.ExpedienteDocService;
import org.madrid.saii.lib.services.ExpedienteService;
import org.madrid.saii.lib.services.ImpresoService;
import org.madrid.saii.lib.services.SolicitudService;
import org.madrid.saii.lib.util.Constantes;
import org.madrid.saii.lib.util.UtilConstantes;
import org.madrid.saii.tramitacion.jsf.InfoUsuarioBean;
import org.madrid.saii.tramitacion.jsf.utils.ConstantesWeb;
import org.madrid.saii.tramitacion.jsf.utils.UtilesWeb;
import org.primefaces.model.UploadedFile;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import atlas.busquedas.domain.AtlasFilter;
import atlas.busquedas.domain.AtlasFilter.Operador;
import atlas.busquedas.domain.AtlasSort;
import atlas.componentes.core.utiles.AtlasMessageUtils;
import atlas.componentes.listapaginada.AtlasListAndCount;
import atlas.componentes.utils.PrimefacesUtils;
import atlas.core.exceptions.ServiceException;
import atlas.core.util.UserUtils;
import atlas.fica.services.FicaService;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;

/**
 * Esta clase representa el Backing Bean
 *
 * @author nttdata
 *
 * @since 10-agost-2022 08:22:25
 *
 * @see ResolucionConvBean
 */
@Slf4j
@Getter
@Setter
@Component("resolucionConvBean")
@Scope("request")
public class ResolucionConvBean {
    // extends CatalogoBean<Convocatoria, Integer>
    // ////////////////////////////////////////////////////////
    // /////////////////////////////// ATRIBUTOS
    // ////////////////////////////////////////////////////////

    /**
     * Id de Convocatoria
     */
    private Integer idConvocatoria;
    
    private Integer itContratos;
    
    /** DTO de la convocatoria **/
    private ConvocatoriaDTO convocatoriaDTO;
    
    
    /**
     * archivoResolucionProvisional
     */
    private UploadedFile archivoResolucion;

    /**
     * archivoProvisionalDefinitiva
     */
    private UploadedFile archivoResolucionDefinitiva;
    
    /** Fichero de la resolución individual de exclusión. */
    private UploadedFile archivoResolucionExclusion;

    /** Fichero de la resolución individual de desistimiento. */
    private UploadedFile archivoResolucionDesistimiento;
    
    /** PDF sin firmar de la resolución de concesión. */
    private UploadedFile archivoResolucionConcesion;

    /** VMM 01/12/26 MD-3320: PDF de la Notificacion de concesion (tipo 307), comun a concedidos y denegados */
    private UploadedFile archivoNotificacionConcesion;

    /** VMM 01/12/26 MD-3320: PDF de la Resolucion definitiva firmada (tipo 304), comun a concedidos y denegados */
    private UploadedFile archivoResolucionFirmadaConcesion;

    /** VMM 01/12/26 MD-3320: cache por peticion de si la convocatoria ya tiene envios del tramite Concesion (413) */
    private Boolean envioConcesionRealizado;
    private Integer idConvocatoriaEnvioConcesionConsultada;
    
    /** Fichero de resolucion propuesta de resolcuion definitiva **/
    private UploadedFile archivoPropuestaDefinitiva;

    /** VMM 17/11/26 MD-3226: Excel con el resultado de la Comisión de selección **/
    private UploadedFile archivoResultadoComision;

    /** VMM 17/11/26 MD-3226: incumplimientos de la última carga del Excel de la Comisión **/
    private List<String> erroresResultadoComision = new ArrayList<>();
    
    /*
     * expedienteDocDTO
     */
    private ExpedienteDocDTO expedienteDocDTO;
    
    
    private Boolean mostrarMensajeElegirFichero = Boolean.FALSE;
    
    /** Subpestaña activa de la resolución de convocatoria. */
    private int pestanaResolucionConvActiva;
    
    /** Indica si se ha seleccionado la resolución conjunta. */
    private Boolean resolucionExclusionDesistimientoConjunta = Boolean.TRUE;

    /** Consulta de los envíos de la convocatoria, reutilizada únicamente durante esta petición. */
    private List<Integer> tramitesResolucionEnviados;
    private Integer idConvocatoriaEnviosConsultados;

    /** VMM 30/11/26 MD-3321: ya se ha enviado la resolucion provisional (420 padre) de la convocatoria */
    private Boolean resolucionProvisionalEnviada;
    private Integer idConvocatoriaResolProvConsultada;
    private boolean errorConsultaEnviosResolucion;
    
    /** Estados provisionales consultados una sola vez durante esta petición. */
    private List<Integer> estadosProvisionalesResolucion;
    private Integer idConvocatoriaProvisionalesConsultados;
    private boolean errorConsultaProvisionalesResolucion;
    
    /** Indicadores de activación de las botoneras de resolución. */
    private Boolean activarBotonesResolucionConjunta = Boolean.TRUE;
    private Boolean activarBotonesResolucionIndividual = Boolean.FALSE;

    /** Referencias de los botones actualizados al cambiar el tipo de resolución. */
    private String botonSubirExclusion = "convocatoriaForm:contenedorSolapas:"
            + "contenedorResolucionConvSolapas:botonSubirResolucionExclusion";
    private String botonDescargarExclusion = "convocatoriaForm:contenedorSolapas:"
            + "contenedorResolucionConvSolapas:botonDescargarResolucionExclusion";
    private String botonSubirDesistimiento = "convocatoriaForm:contenedorSolapas:"
            + "contenedorResolucionConvSolapas:botonSubirResolucionDesistimiento";
    private String botonDescargarDesistimiento = "convocatoriaForm:contenedorSolapas:"
            + "contenedorResolucionConvSolapas:botonDescargarResolucionDesistimiento";
    private String botoneraResolucionExclusionDesistimiento = "convocatoriaForm:contenedorSolapas:"
            + "contenedorResolucionConvSolapas:botoneraResolucionExclusionDesistimiento";
    
    private boolean mostrarMensajeElegirFicheroPropDef = false;
    
    /** Caché por petición para evitar consultar la convocatoria completa múltiples veces. */
    private Integer idConvocatoriaIndicadoresConsultados;
    private boolean mostrarBotoneraPropDef;
    
    private boolean notifResDefActivo;
    private Boolean existenPendientesGestionDefinitivo;

    private boolean notifResDefInactivo;
    
    // Atributos para el diálogo de confirmación
    private int numExpedientesConfirmarConcedido;
    private int numExpedientesConfirmarDenegado;

    // ////////////////////////////////////////////////////////
    // /////////////////////////////// SERVICIOS
    // ////////////////////////////////////////////////////////

    /**
     * Servicio de SolicitudService
     */
    @Autowired
    @Qualifier("convocatoriaService")
    private ConvocatoriaService convocatoriaService;
    
    @Autowired
    @Qualifier("expedienteDocService")
    private ExpedienteDocService expedienteDocService;
    
    
    /**
     * Servicio de expedienteService
     */
    @Autowired
    @Qualifier("expedienteService")
    private ExpedienteService expedienteService;
    
    /**
     * Servicio de expedienteService
     */
    @Autowired
    @Qualifier("impresoService")
    private ImpresoService impresoService;
    
    
    @Autowired
    @Qualifier("solicitudService")
    private SolicitudService solicitudService;
    
    
    /** Servicio de Fica. */
    @Autowired
    @Qualifier("ficaService")
    private FicaService ficaService;
    
    /**
     * Servicio de documentoPtfrService
     */
    @Autowired
    @Qualifier("documentoPtfrService")
    private DocumentoPtfrService documentoPtfrService;
    
    
    /**
     * Servicio de catalogosValoresService
     */
    @Autowired
    @Qualifier("catalogosValoresService")
    private CatalogosValoresService catalogosValoresService;
    
    
    @Autowired
    @Qualifier("expedienteDAO")
    private ExpedienteDAO expedienteDAO;
    
    @Autowired
    @Qualifier("utilConstantes")
    private UtilConstantes utilConstantes;
    
    /**
     * Servicio de ConvocatoriaAct
     */
    @Autowired
    @Qualifier("convocatoriaActService")
    private ConvocatoriaActService convocatoriaActService;
    
    @Autowired
    @Qualifier("convocatoriaDAO")
    private ConvocatoriaDAO convocatoriaDAO;

    // ////////////////////////////////////////////////////////
    // /////////////////////////////// BEANS
    // ////////////////////////////////////////////////////////
    /** InforUsuario */
    @Autowired
    @Qualifier("infoUsuarioBean")
    private InfoUsuarioBean infoUsuarioBean;
    
    private ConvocatoriasBean convocatoriasBean;
    
    
    /**
     * ExpedienteBean
     */
    private ExpedienteBean expedienteBean;
    
    /**
     * ExpedienteBean
     */
    private ResolucionBean resolucionBean;
    

    // ////////////////////////////////////////////////////////
    // /////////////////////////////// CONSTRUCTORES
    // ////////////////////////////////////////////////////////

    /**
     * Constructor por defecto.
     *
     * Se realizan las operaciones de inicialización del ManagedBean que no
     * están en el constructor padre
     */
    public ResolucionConvBean() {
        super();
        this.inicializarDocumento();
    }

    // ////////////////////////////////////////////////////////
    // /////////////////////////////// PUBLIC ACTIONS
    // ////////////////////////////////////////////////////////
    /**
     * Setear IdConvocatoria
     *
     * @param pIdConvocatoria
     */
    public void setearIdConvocatoria(Integer pIdConvocatoria) {

        // Sólo debe ejecutarse tras la primera vez que se renderiza la pantalla
        // En las siguientes el id convocatoria está guardado con
        // AtlasGuardarEstado
        if (this.idConvocatoria == null) {
            this.idConvocatoria = pIdConvocatoria;
        }
    }

//    /**
//     * Metodo que se ejecuta después del constructor.
//     */
//    @PostConstruct
//    public void init() {
//
//        this.inicializarDocumento();
//
//    }
    
    
    /**
     * Metodo que inicializa el documento. Pone el ConvocatoriaDocDTO,nombre de
     * los archivos y el tipo de Documento como nuevo.
     */
    public void inicializarDocumento() {
        this.expedienteDocDTO = new ExpedienteDocDTO();
        this.archivoResolucion = null;
        this.archivoResolucionDefinitiva = null;
        this.archivoResolucionConcesion = null;
    }
    
    /**
     * método que resolverá la convocatoria cuando los estados de los
     * expedientes esten en terminado
     */
    public void resolverConvocatoria() {
        List<String> listMensajesError = new ArrayList<>(); 
        try {            
            if (Objects.nonNull(this.idConvocatoria)) {
                               
                ConvocatoriaDTO convocatoriaDTO = this.expedienteService
                        .resolver(this.idConvocatoria, listMensajesError);
                
                if (Boolean.TRUE.equals(this.verificarRangoFechas(convocatoriaDTO))) {

                    this.convocatoriasBean.setConvocatoriaDTO(convocatoriaDTO);
                    this.convocatoriasBean.setModoConsulta(Boolean.TRUE);
                    //esto no es necesario porque ya se setea el filtro al entrar en ADMIN cuando vea que está Resuelta la convocatoria
                    //this.convocatoriasBean.setConvocatoriasResueltaFilter(Boolean.TRUE); //esta propiedad no está en la clase padre CatalogoBean
                                        
                    //TODO VMM 11/06/25 esto se ha quedado obsoleto pero se usará, ahora mismo ese valor no existe
                    convocatoriaDTO.setIdEstadoResolucion(4);  
                    this.convocatoriaService.guardar(convocatoriaDTO);
                    
                    AtlasMessageUtils
                        .addInfoMessageFromBundle(ConstantesWeb.Mensajes.RESOLVER_CONVOCATORIA_OK);
                }
            } 
        }catch (ServiceException e) {
            if (Constantes.Error.CODIGO_EXCEPTION_PERSONALIZADA.equals(e.getKeyExcepcion())) {
                
                // Ahora añadir los mensajes ordenados al bundle
                AtlasMessageUtils.addErrorMessage("Debe ir al módulo de SAII_ADMINISTRACIÓN solapa: ");
                Collections.sort(listMensajesError);
                for (String mensaje : listMensajesError) {
                    AtlasMessageUtils.addErrorMessage(mensaje);
                }
            } else {
                AtlasMessageUtils
                        .addErrorMessage(Constantes.Error.ERROR_AL_INTENTAR_RESOLVER_CONVOCATORIA);
            }
        }
    }
    
    /**
     * método que resolverá la convocatoria cuando los estados de los
     * expedientes esten en terminado
     */
    public void resolverConvocatoriaProv() {
        try {
            if (Objects.nonNull(this.idConvocatoria)) {
                
                ConvocatoriaDTO convo = this.convocatoriaService.buscarId(this.idConvocatoria);
                //TODO VMM 11/06/25 esto se ha quedado obsoleto pero se usará, poner la constante correcta...
                convo.setIdEstadoResolucion(2);
                this.convocatoriaService.guardar(convo);
                
              AtlasMessageUtils.addInfoMessageFromBundle(ConstantesWeb.Mensajes.RESOLVER_CONVOCATORIA_PROV_OK);

            } 
        }catch (ServiceException e) {
            if (Constantes.Error.CODIGO_EXCEPTION_PERSONALIZADA.equals(e.getKeyExcepcion())) {
                AtlasMessageUtils.addErrorMessage(e.getMessage());
            } else {
                AtlasMessageUtils
                        .addErrorMessage(Constantes.Error.ERROR_AL_INTENTAR_RESOLVER_CONVOCATORIA);
            }
        }
    }
    

    /**
     * método para habilitar y deshabilitar el boton de resolver convocatoria
     *
     * @return
     */
    public Boolean habilitarBotonResolverConvocatoria() {
        Boolean habilitar = Boolean.FALSE;
//        Boolean documentoSubido = Boolean.FALSE;
        
        try {
            
            if (Boolean.FALSE.equals(this.convocatoriasBean.isModoConsulta())) {
                
                ConvocatoriaDTO dto = this.convocatoriaService.buscarId(this.idConvocatoria);
                this.comprobarGestoresExcep(dto);
               // dto.setEsGestorConcesion(this.convocatoriasBean.getConvocatoriaDTO().getEsGestorConcesion());
               // dto.setEsGestorJCT(this.convocatoriasBean.getConvocatoriaDTO().getEsGestorJCT());
                
                
//                  ExpedienteDocDTO expeDocDTO = getExpedienteDocDTO(Constantes.TipoDocumento.RESOLUCION_CONVOCATORIA_PROVISIONAL);
//                if (expeDocDTO != null && expeDocDTO.getCdFica() != null) {
//                    documentoSubido = Boolean.TRUE;
//                }

                if (Objects.nonNull(dto) && Objects.nonNull(dto.getIdConvocatoria())
                        && utilConstantes.getGlobalCatalogosValores().get(Constantes.EstadoConvocatoria.FINALIZADO_PLAZO_PRESENTACION_SOLICITUDES).equals(dto.getIdEstado().getIdValor())
                        && !dto.isEsGestorJCT()
                        && !dto.isEsGestorConcesion()
//                        && Boolean.TRUE.equals(documentoSubido.equals(Boolean.FALSE))
                        && Boolean.FALSE.equals(this.infoUsuarioBean.getRolGestorExterno()) //MD-2563 incluimos que no puedan acceder a estas acciones los gestores ext
                        ) {
                    habilitar = Boolean.TRUE;
                }
            }
        } catch (ServiceException e) {
            AtlasMessageUtils.addErrorMessage(Constantes.Error.ERROR_ID_CONVOCATORIA);
        }

        return habilitar;
    }

     private void comprobarGestoresExcep(ConvocatoriaDTO conv) {
        //si tiene gestores excepcionales 
       if (conv.getListConvocatoriaGest() != null && !conv.getListConvocatoriaGest().isEmpty()) {
           
           for (ConvocatoriaGestorDTO convGest: conv.getListConvocatoriaGest()) {
               //vemos si alguno es el usuario logado y es ese caso le deshabilitamos las pestañas correspondientes
               if (convGest.getCdUsuario().equals(this.infoUsuarioBean.getLogin())) {
                   
                   if (convGest.getTipoTramite() != null && convGest.getTipoTramite() == 1 ) {  //gestor para concesion
                       conv.setEsGestorConcesion(true);
                   }else if (convGest.getTipoTramite() != null && convGest.getTipoTramite() == 2 ) {  //gestor para JCT                      
                       conv.setEsGestorJCT(true);
                   }
               }
           }
       }
        
    }
     
     /**
     *
     * @return
     */
    private Boolean verificarRangoFechas(ConvocatoriaDTO convocatoriaDTO) {
        Boolean esValido = Boolean.TRUE;

        // si la fecha de fin de contrato es menor o igual a la de inicio de contrato --> error
        if (convocatoriaDTO != null && convocatoriaDTO.getFcIniContrato() != null && convocatoriaDTO.getFcFinContrato() != null) {
            if (convocatoriaDTO.getFcFinContrato().before(convocatoriaDTO.getFcIniContrato())
                || convocatoriaDTO.getFcIniContrato().equals(convocatoriaDTO.getFcFinContrato())) {
                    AtlasMessageUtils.addErrorMessage(Constantes.Error.ERROR_MENSAJE_FECHAS_CONTRATO_VACIO);
                    esValido = Boolean.FALSE;
            }
        }
        return esValido;
    }

    
    /**
     * 
     */
    public void enviarColaPortafirmasProvisional() {
        ExpedienteDTO exp = null;
        try {

            if (this.convocatoriaDTO == null) {
                this.convocatoriaDTO = this.convocatoriaService.buscarId(this.idConvocatoria);
            }
            
            
            List<SolicitudDTO> listaSol = this.solicitudService.buscarPorIdConvocatoria(this.idConvocatoria);               
            if(!listaSol.isEmpty()) {
                
                for (SolicitudDTO solicitudDTO : listaSol) {
                    List<Expediente> listaexpedientes = this.expedienteDAO.recuperarExpedientesByIdSolicitud(solicitudDTO.getIdSolicitud());  
                    
                    if(!listaexpedientes.isEmpty()) {
                       exp = this.expedienteService.buscarId(listaexpedientes.get(0).getIdExpediente());    
                        break;
                    }
                }               
            }


            if (Objects.nonNull(exp) && Objects.nonNull(exp.getIdExpediente())) {
                
                ExpedienteDocDTO expeDocDTO = getExpedienteDocDTO(utilConstantes.getGlobalCatalogosValores().get(Constantes.TipoDocumento.RESOLUCION_CONVOCATORIA_PROVISIONAL));
                
                if (expeDocDTO != null && expeDocDTO.getCdFica() != null) {
                    
                    FicaFichero ficaFichero = this.ficaService.recuperar(expeDocDTO.getCdFica());
                    Boolean insertado = documentoPtfrService.guardarEnvioEnDcoumentoPTFR(this.convocatoriaDTO, exp,
                            exp.getIdExpediente(), 
                            utilConstantes.getGlobalCatalogosValores().get(Constantes.Tramite.RESOLUCION_CONVOCATORIA_PROVISIONAL),
                            ficaFichero.getDatosFichero(), null, null, null);
                    
                    if (insertado.equals(Boolean.TRUE)) {
                        expeDocDTO.setEstadoDTO(this.catalogosValoresService
                                .buscarId(utilConstantes.getGlobalCatalogosValores().get(Constantes.EstadoDocumento.ENVIO_COLA_NOTIFICACIONES)));
                        this.expedienteDocService.guardarConHistorico(expeDocDTO,
                                UserUtils.getUserName().toUpperCase());
                        AtlasMessageUtils.addInfoMessageFromBundle(
                                ConstantesWeb.Mensajes.ENVIO_COLA_PORTAFIRMAS_CORRECTO);
                    } else {
                        AtlasMessageUtils.addErrorMessageFromBundle(
                                ConstantesWeb.Err.ERROR_ENVIAR_PORTAFIRMA);
                    }
                } else {
                    AtlasMessageUtils.addErrorMessageFromBundle(
                            ConstantesWeb.Mensajes.ERROR_CODIGO_FICA_FALTANTE);
                }
            }

//            PrimeFaces.current().ajax().update(this.formularioResolucion);
//            PrimeFaces.current().ajax().update(this.campoEstadoExpediente);
//            PrimeFaces.current().ajax().update(this.solapaResolucion);

        } catch (ServiceException e) {
            if (e.getKeyExcepcion() == null) {
                AtlasMessageUtils.addErrorMessage(e.getMessage());
            } else {
                AtlasMessageUtils
                        .addErrorMessageFromBundle(ConstantesWeb.Err.ERROR_ENVIAR_PORTAFIRMA);
            }
        }

    }
    
    /**
     * 
     */
    public void enviarColaPortafirmasDefinitivo() {
        ExpedienteDTO exp = null;
        try {

            
            if (this.convocatoriaDTO == null) {
                this.convocatoriaDTO = this.convocatoriaService.buscarId(this.idConvocatoria);
            }

            List<SolicitudDTO> listaSol = this.solicitudService.buscarPorIdConvocatoria(this.idConvocatoria);               
            if(!listaSol.isEmpty()) {
                
                for (SolicitudDTO solicitudDTO : listaSol) {
                    List<Expediente> listaexpedientes = this.expedienteDAO.recuperarExpedientesByIdSolicitud(solicitudDTO.getIdSolicitud());  
                    
                    if(!listaexpedientes.isEmpty()) {
                       exp = this.expedienteService.buscarId(listaexpedientes.get(0).getIdExpediente());    
                        break;
                    }
                }               
            }


            if (Objects.nonNull(exp) && Objects.nonNull(exp.getIdExpediente())) {
                ExpedienteDocDTO expeDocDTO = getExpedienteDocDTO(utilConstantes.getGlobalCatalogosValores().get(Constantes.TipoDocumento.RESOLUCION_CONVOCATORIA_DEFINITIVO));
                if (expeDocDTO != null && expeDocDTO.getCdFica() != null) {
                    FicaFichero ficaFichero = this.ficaService.recuperar(expeDocDTO.getCdFica());
                    Boolean insertado = documentoPtfrService.guardarEnvioEnDcoumentoPTFR( this.convocatoriaDTO,exp, exp.getIdExpediente(), 
                            utilConstantes.getGlobalCatalogosValores().get(Constantes.Tramite.RESOLUCION_CONVOCATORIA_DEFINITIVO),
                            ficaFichero.getDatosFichero(), null, null, null);
                    if (insertado.equals(Boolean.TRUE)) {
                        expeDocDTO.setEstadoDTO(this.catalogosValoresService
                                .buscarId(utilConstantes.getGlobalCatalogosValores().get(Constantes.EstadoDocumento.ENVIO_COLA_NOTIFICACIONES)));
                        this.expedienteDocService.guardarConHistorico(expeDocDTO,
                                UserUtils.getUserName().toUpperCase());
                        AtlasMessageUtils.addInfoMessageFromBundle(
                                ConstantesWeb.Mensajes.ENVIO_COLA_PORTAFIRMAS_CORRECTO);
                    } else {
                        log.error(ConstantesWeb.Err.ERROR_ENVIAR_PORTAFIRMA);
                        AtlasMessageUtils.addErrorMessageFromBundle(
                                ConstantesWeb.Err.ERROR_ENVIAR_PORTAFIRMA);
                    }
                } else {
                    log.error(ConstantesWeb.Mensajes.ERROR_CODIGO_FICA_FALTANTE);
                    AtlasMessageUtils.addErrorMessageFromBundle(
                            ConstantesWeb.Mensajes.ERROR_CODIGO_FICA_FALTANTE);
                }
            }

//            PrimeFaces.current().ajax().update(this.formularioResolucion);
//            PrimeFaces.current().ajax().update(this.panelEstadoResolucion);
//            PrimeFaces.current().ajax().update(this.campoEstadoExpediente);
//            PrimeFaces.current().ajax().update(this.solapaResolucion);

        } catch (ServiceException e) {
            log.error(ConstantesWeb.Err.ERROR_ENVIAR_PORTAFIRMA, e.getMessage());
            if (e.getKeyExcepcion() == null) {
                AtlasMessageUtils.addErrorMessage(e.getMessage());
            } else {
                AtlasMessageUtils
                        .addErrorMessageFromBundle(ConstantesWeb.Err.ERROR_ENVIAR_PORTAFIRMA);
            }
        }

    }
    
    
    
    /**
     * Metodo para habilitar el boton de enviar a la cola de portafirmas
     *
     * @param esModoConsulta
     * @return
     */
    public Boolean habilitarEnviarColaPortafirmasProvisional(Boolean esModoConsulta) {

        Boolean habilitar = Boolean.TRUE;
        Boolean tieneFica = Boolean.FALSE;
        Boolean tieneEstadosDoc = Boolean.FALSE;
        List<Integer> lstEstadosDoc = new ArrayList<>();
        lstEstadosDoc.add(utilConstantes.getGlobalCatalogosValores().get(Constantes.EstadoDocumento.ENVIADO_A_PTFR));
        lstEstadosDoc.add(utilConstantes.getGlobalCatalogosValores().get(Constantes.EstadoDocumento.ENVIO_COLA_NOTIFICACIONES));

        ExpedienteDocDTO expeDocDTO = getExpedienteDocDTO(
                utilConstantes.getGlobalCatalogosValores().get(Constantes.TipoDocumento.RESOLUCION_CONVOCATORIA_PROVISIONAL));

        if (expeDocDTO != null && expeDocDTO.getCdFica() != null) {
            tieneFica = Boolean.TRUE;
        }

        if (expeDocDTO != null && expeDocDTO.getEstadoDTO() != null
                && expeDocDTO.getEstadoDTO().getIdValor() != null) {
            tieneEstadosDoc = lstEstadosDoc.contains(expeDocDTO.getEstadoDTO().getIdValor());
        }

        if (Boolean.TRUE.equals(esModoConsulta) || Boolean.FALSE.equals(tieneFica)
                || Boolean.TRUE.equals(tieneEstadosDoc)
                || Boolean.TRUE.equals(this.infoUsuarioBean.getRolGestorExterno()) //MD-2563 incluimos que no puedan acceder a estas acciones los gestores ext
                ) {
            habilitar = Boolean.FALSE;
        }

        return habilitar;

    }
    
    
    /**
     * Metodo para habilitar el boton de enviar a la cola de portafirmas
     *
     * @param esModoConsulta
     * @return
     */
    public Boolean habilitarEnviarColaPortafirmasDefinitivo(Boolean esModoConsulta) {

        Boolean habilitar = Boolean.TRUE;
        Boolean tieneFica = Boolean.FALSE;
        Boolean tieneEstadosDoc = Boolean.FALSE;
        List<Integer> lstEstadosDoc = new ArrayList<>();
        lstEstadosDoc.add(utilConstantes.getGlobalCatalogosValores().get(Constantes.EstadoDocumento.ENVIADO_A_PTFR));
        lstEstadosDoc.add(utilConstantes.getGlobalCatalogosValores().get(Constantes.EstadoDocumento.ENVIO_COLA_NOTIFICACIONES));

        ExpedienteDocDTO expeDocDTO = getExpedienteDocDTO(
                utilConstantes.getGlobalCatalogosValores().get(Constantes.TipoDocumento.RESOLUCION_CONVOCATORIA_DEFINITIVO));

        if (expeDocDTO != null && expeDocDTO.getCdFica() != null) {
            tieneFica = Boolean.TRUE;
        }

        if (expeDocDTO != null && expeDocDTO.getEstadoDTO() != null
                && expeDocDTO.getEstadoDTO().getIdValor() != null) {
            tieneEstadosDoc = lstEstadosDoc.contains(expeDocDTO.getEstadoDTO().getIdValor());
        }
        

        if (Boolean.TRUE.equals(esModoConsulta) || Boolean.FALSE.equals(tieneFica)
                || Boolean.TRUE.equals(tieneEstadosDoc)
                || Boolean.TRUE.equals(this.infoUsuarioBean.getRolGestorExterno()) //MD-2563 incluimos que no puedan acceder a estas acciones los gestores ext
                ) {
            habilitar = Boolean.FALSE;
        }

        return habilitar;

    }

    
    
    
    public ExpedienteDocDTO getExpedienteDocDTO(Integer tipoDocumento) {
        
        return this.getExpedienteDocDTO(tipoDocumento, null);
    }

    /**
     * Recupera el documento de la convocatoria por tipo y, si se indica, por
     * trámite.
     *
     * @param tipoDocumento tipo documental
     * @param tramite trámite del documento
     * @return documento encontrado
     */
    private ExpedienteDocDTO getExpedienteDocDTO(Integer tipoDocumento, Integer tramite) {

        ExpedienteDocDTO expeDocDTO = new ExpedienteDocDTO();

        try {

            List<AtlasFilter> filtroExpeDocProv = new ArrayList<>();
            filtroExpeDocProv.add(new AtlasFilter(Constantes.Filtro.FILTRO_FCBAJA, Operador.NULL));
            filtroExpeDocProv
                    .add(new AtlasFilter(Constantes.Filtro.FILTRO_COMPONENTE_TIPO_DOCUMENTO,
                            tipoDocumento, Operador.EQUALS));
            
            if (tramite != null) {
                filtroExpeDocProv.add(new AtlasFilter(Constantes.Filtro.FILTRO_TRAMITE,
                        tramite, Operador.EQUALS));
            }
            
            List<SolicitudDTO> listaSol = this.solicitudService.buscarPorIdConvocatoria(this.idConvocatoria);               
            if(!listaSol.isEmpty()) {
                
                for (SolicitudDTO solicitudDTO : listaSol) {
                    List<Expediente> listaexpedientes = this.expedienteDAO.recuperarExpedientesByIdSolicitud(solicitudDTO.getIdSolicitud());  
                    
                    if(!listaexpedientes.isEmpty()) {
                        filtroExpeDocProv.add(new AtlasFilter(
                                Constantes.Filtro.FILTRO_EXPEDIENTE_IDEXPEDIENTE,
                                listaexpedientes.get(0).getIdExpediente(),
                                Operador.EQUALS));
                        break;
                    }
                    
                }
               
            }

            
            List<AtlasSort> ordenamientoHist = new ArrayList<>();
            ordenamientoHist.add(new AtlasSort(Constantes.Filtro.FILTRO_FECHA_ALTA, false));
            List<ExpedienteDocDTO> lstExpeDocDTO = this.expedienteDocService.buscar(0, -1,
                    filtroExpeDocProv, ordenamientoHist);
            if (lstExpeDocDTO != null && !lstExpeDocDTO.isEmpty() && lstExpeDocDTO.get(0) != null) {
                expeDocDTO = lstExpeDocDTO.get(0);
            }

        } catch (Exception e) {
            AtlasMessageUtils.addErrorMessage(e.getMessage());

        }

        return expeDocDTO;

    }
    
    /**
     * 
     */
    public void subirResolucionProvisionalDialog() {
        PrimefacesUtils.mostrarPopupPF("dialogSubirResolucionProvisionalConv");
    }

    /** 
     * 
     */
    public void cerrarSubirResolucionProvisionalDialog() {
        PrimefacesUtils.ocultarPopupPF("dialogSubirResolucionProvisionalConv");
    }

    
    public void cargarFicheroProvisional() {

        try {
            Integer tramite = null;

            if (this.archivoResolucion.getFileName() != null) {
                this.prepararMetadatosFica(this.archivoResolucion,
                        utilConstantes.getGlobalCatalogosValores().get(Constantes.TipoDocumento.RESOLUCION_CONVOCATORIA_PROVISIONAL), tramite);
                this.expedienteDocDTO = this.expedienteDocService
                        .subirDocumentoFica(this.expedienteDocDTO);
                this.guardarDocumento();

//                this.recuperarValoresVariablesExpediente(this.expedienteBean.getExpedienteDTO());
                this.mostrarMensajeElegirFichero = Boolean.FALSE;
            } else {
                this.mostrarMensajeElegirFichero = Boolean.TRUE;
                PrimefacesUtils.mostrarPopupPF("dialogSubirResolucionProvisional");
            }
        } catch (ServiceException e) {
            AtlasMessageUtils
                    .addErrorMessageFromBundle(ConstantesWeb.Mensajes.DOCUMENTO_MENSAJE_SUBIDA_KO);
            log.error(e.getMessage());
        }
    }
    
    
    /**
     * Metodo que se invoca tras aceptar el popup de guardado.
     */
    public void guardarDocumento() {

        try {

            this.expedienteDocService.guardar(this.expedienteDocDTO);

            AtlasMessageUtils
                    .addInfoMessageFromBundle(ConstantesWeb.Mensajes.DOCUMENTO_MENSAJE_SUBIDA_OK);

        } catch (ServiceException e) {

            if (Constantes.Error.CODIGO_EXCEPTION_PERSONALIZADA.equals(e.getKeyExcepcion())) {
                AtlasMessageUtils.addErrorMessage(e.getMessage());
            } else {
                AtlasMessageUtils.addErrorMessageFromBundle(
                        ConstantesWeb.Mensajes.DOCUMENTO_MENSAJE_SUBIDA_KO);
                log.error(e.getMessage());
            }

            this.expedienteDocDTO.setFicaMetadatos(new FicaMetadatos());

        }
    }
    
    /**
     * 
     * @param archivoResolucion
     * @param propuestaResolucion
     * @param tramite
     * @return
     */
    public ExpedienteDocDTO prepararMetadatosFica(UploadedFile archivoResolucion,
            Integer propuestaResolucion, Integer tramite) {

        if (Objects.nonNull(archivoResolucion)) {

            try {
                ExpedienteDocDTO expeDocDTO = getExpedienteDocDTO(propuestaResolucion, tramite);
                InputStream fileInputStream = archivoResolucion.getInputstream();
                String nombreArchivo = archivoResolucion.getFileName();
                this.expedienteDocDTO.setIdExpedienteDoc(
                        expeDocDTO != null && expeDocDTO.getIdExpedienteDoc() != null
                                ? expeDocDTO.getIdExpedienteDoc()
                                : null);
                
               
                List<SolicitudDTO> listaSol = this.solicitudService.buscarPorIdConvocatoria(this.idConvocatoria);   
                
                if(!listaSol.isEmpty()) {
                    
                    for (SolicitudDTO solicitudDTO : listaSol) {
                        List<Expediente> listaexpedientes = this.expedienteDAO.recuperarExpedientesByIdSolicitud(solicitudDTO.getIdSolicitud());  
                        
                        if(!listaexpedientes.isEmpty()) {
                            
                            ExpedienteDTO exp = this.expedienteService.buscarIdSimple(listaexpedientes.get(0).getIdExpediente(), Boolean.FALSE);                            
                            this.expedienteDocDTO.setExpedienteDTO(exp);
                            break;
                        }
                        
                    }
                   
                }

                this.expedienteDocDTO.setEstadoDTO(this.catalogosValoresService
                        .buscarId(utilConstantes.getGlobalCatalogosValores().get(Constantes.EstadoDocumento.REVISION_OK)));
                this.expedienteDocDTO.setTipoDocumentoDTO(
                        this.catalogosValoresService.buscarId(propuestaResolucion));
                this.expedienteDocDTO.setFicaMetadatos(new FicaMetadatos());
                this.expedienteDocDTO.setCdFica(expeDocDTO != null && expeDocDTO.getCdFica() != null
                        ? expeDocDTO.getCdFica()
                        : null);
                this.expedienteDocDTO.getFicaMetadatos().setNombreFichero(nombreArchivo);
                this.expedienteDocDTO.getFicaMetadatos().setFechaFichero(new Date());
                this.expedienteDocDTO.getFicaMetadatos().setExtension(nombreArchivo
                        .substring(nombreArchivo.indexOf('.') + 1, nombreArchivo.length()));
                this.expedienteDocDTO.getFicaMetadatos()
                        .setUsuario(UserUtils.getUserName().toUpperCase());
                this.expedienteDocDTO.getFicaMetadatos().setEncriptar(false);
                this.expedienteDocDTO.setContenidoFichero(IOUtils.toByteArray(fileInputStream));
                this.expedienteDocDTO
                        .setCdUsuAlta(expeDocDTO != null && expeDocDTO.getCdUsuAlta() != null
                                ? expeDocDTO.getCdUsuAlta()
                                : null);
                this.expedienteDocDTO
                        .setFcAltaFila(expeDocDTO != null && expeDocDTO.getFcAltaFila() != null
                                ? expeDocDTO.getFcAltaFila()
                                : null);
                this.expedienteDocDTO
                        .setCdUsuModif(expeDocDTO != null && expeDocDTO.getIdExpedienteDoc() != null
                                ? UserUtils.getUserName().toUpperCase()
                                : null);
                this.expedienteDocDTO.setFcModifFila(
                        expeDocDTO != null && expeDocDTO.getIdExpedienteDoc() != null ? new Date()
                                : null);
                this.expedienteDocDTO.setTramiteDTO(tramite == null ? new CatalogosValoresDTO()
                        : this.catalogosValoresService.buscarId(tramite));

            } catch (IOException e) {
                AtlasMessageUtils.addErrorMessageFromBundle(
                        ConstantesWeb.Mensajes.DOCUMENTO_MENSAJE_SUBIDA_KO);
                log.error(e.getMessage());
            } catch (ServiceException e) {
                AtlasMessageUtils.addErrorMessageFromBundle(
                        ConstantesWeb.Mensajes.DOCUMENTO_MENSAJE_SUBIDA_KO);
                log.error(e.getMessage());
            }

        } else {

            AtlasMessageUtils
                    .addErrorMessageFromBundle(ConstantesWeb.Mensajes.DOCUMENTO_MENSAJE_SUBIDA_KO);
            log.info(ConstantesWeb.Mensajes.DOCUMENTO_MENSAJE_SUBIDA_KO);

        }

        return this.expedienteDocDTO;

    }
    
    
    
    
    public void subirResolucionDefinitivaDialog() {
        PrimefacesUtils.mostrarPopupPF("dialogSubirResolucionDefinitivaConv");
    }

    /** 
     * 
     */
    public void cerrarSubirResolucionDefinitivaDialog() {
        PrimefacesUtils.ocultarPopupPF("dialogSubirResolucionDefinitivaConv");
    }
    
    /**
     * Abre el diálogo de subida de la resolución conjunta de exclusión y
     * desistimiento.
     */
    public void subirResolucionExclusionDesistimientoDialog() {
        this.archivoResolucionDefinitiva = null;
        this.mostrarMensajeElegirFichero = Boolean.FALSE;
        PrimefacesUtils.mostrarPopupPF("dialogSubirResolucionExclusionDesistimiento");
    }

    /**
     * Cierra el diálogo de subida de la resolución conjunta de exclusión y
     * desistimiento.
     */
    public void cerrarSubirResolucionExclusionDesistimientoDialog() {
        this.archivoResolucionDefinitiva = null;
        this.mostrarMensajeElegirFichero = Boolean.FALSE;
        PrimefacesUtils.ocultarPopupPF("dialogSubirResolucionExclusionDesistimiento");
    }
    
    /**
     * Abre el diálogo de subida de la resolución de concesión.
     */
    public void subirResolucionConcesionDialog() {
        this.archivoResolucionConcesion = null;
        this.mostrarMensajeElegirFichero = Boolean.FALSE;
        PrimefacesUtils.mostrarPopupPF("dialogSubirResolucionConcesion");
    }

    /**
     * Cierra el diálogo de subida de la resolución de concesión.
     */
    public void cerrarSubirResolucionConcesionDialog() {
        this.archivoResolucionConcesion = null;
        this.mostrarMensajeElegirFichero = Boolean.FALSE;
        PrimefacesUtils.ocultarPopupPF("dialogSubirResolucionConcesion");
    }

    /**
     * Indica si se puede subir o sustituir el PDF antes de su envío.
     */
    public boolean habilitarBotonSubirResolucionConcesion() {
        if (!this.permitirModificarResolucionConcesion()) {
            return false;
        }
        try {
            List<ResolucionConcesionDTO> expedientes =
                    this.obtenerExpedientesPendientesResolucionConcesion();
            return !expedientes.isEmpty();
        } catch (ServiceException e) {
            log.error(e.getMessage(), e);
            return false;
        }
    }

    private boolean permitirModificarResolucionConcesion() {
        return this.idConvocatoria != null
                && !Boolean.TRUE.equals(this.convocatoriasBean.isModoConsulta())
                && !Boolean.TRUE.equals(this.infoUsuarioBean.getRolGestorExterno());
    }

    /**
     * Sube el mismo PDF a los expedientes pendientes de concesión.
     */
    public void cargarFicheroResolucionConcesion() {
        if (!this.habilitarBotonSubirResolucionConcesion()) {
            AtlasMessageUtils.addErrorMessageFromBundle(
                    ConstantesWeb.Mensajes.DOCUMENTO_MENSAJE_SUBIDA_KO);
            return;
        }
        UploadedFile archivo = this.archivoResolucionConcesion;
        if (archivo != null && archivo.getFileName() != null
                && (!"pdf".equalsIgnoreCase(FilenameUtils.getExtension(archivo.getFileName()))
                        || archivo.getSize() == 0)) {
            AtlasMessageUtils.addErrorMessageFromBundle("resolucion.concesion.documento.pdf");
            PrimefacesUtils.mostrarPopupPF("dialogSubirResolucionConcesion");
            return;
        }
        this.guardarFicheroResolucionConcesion(archivo);
    }
    
    public boolean habilitarBotonDescargarResolucionConcesion() {
        if (this.idConvocatoria == null) {
            return false;
        }
        ExpedienteDocDTO documento = this.getDocumentoResolucionConcesion();
        return documento != null && documento.getCdFica() != null;
    }
    
    public void descargarFicheroResolucionConcesion() {
        if (this.idConvocatoria != null) {
            this.descargarDocumentoResolucion(this.getDocumentoResolucionConcesion());
        }
    }
    
    public boolean habilitarEnviarResolucionConcesionPortafirmas() {
        if (!this.permitirModificarResolucionConcesion()) {
            return false;
        }
        try {
            for (ResolucionConcesionDTO expediente : this.obtenerExpedientesPendientesResolucionConcesion()) {
                ExpedienteDocDTO documento = this.getDocumentoResolucionConcesion(expediente.getIdExpediente());
                if (documento != null && documento.getCdFica() != null) {
                    return true;
                }
            }
        } catch (ServiceException e) {
            log.error(e.getMessage(), e);
        }
        return false;
    }

    public void enviarResolucionConcesionPortafirmas() {
        if (!this.habilitarEnviarResolucionConcesionPortafirmas()) {
            AtlasMessageUtils.addErrorMessageFromBundle(ConstantesWeb.Err.ERROR_ENVIAR_PORTAFIRMA);
            return;
        }
        this.enviarResolucionConcesionPortafirmasValidada();
    }

    // =========================================================================
    // VMM 01/12/26 MD-3320: documento "Notificacion" (tipo 307, tramite Concesion 413), comun a todos
    // los expedientes de los listados Concedidos y Denegados. Es el que se firma en Portafirmas y se
    // notifica por NOTE.
    // =========================================================================

    /**
     * VMM 01/12/26 MD-3320: solo el Gestor asignado (no gestor excepcional), el Administrador y el
     * Superadministrador, fuera de modo consulta y mientras no haya ningun envio del tramite Concesion
     * (413) en la convocatoria. Auditor, Gestor externo y gestores excepcionales solo descargan.
     */
    public boolean habilitarSubirNotificacionConcesion() {
        if (this.idConvocatoria == null && this.convocatoriasBean != null
                && this.convocatoriasBean.getConvocatoriaDTO() != null) {
            this.idConvocatoria = this.convocatoriasBean.getConvocatoriaDTO().getIdConvocatoria();
        }
        if (this.idConvocatoria == null || Boolean.TRUE.equals(this.convocatoriasBean.isModoConsulta())) {
            return false;
        }
        return this.perfilPermiteSubirNotificacionConcesion() && !this.isEnvioConcesionRealizado();
    }

    /** VMM 01/12/26 MD-3320: perfiles que pueden subir o sustituir la Notificacion */
    private boolean perfilPermiteSubirNotificacionConcesion() {
        if (Boolean.TRUE.equals(this.infoUsuarioBean.getRolAdministrador())
                || Boolean.TRUE.equals(this.infoUsuarioBean.getRolSuperAdministrador())) {
            return true;
        }
        if (!Boolean.TRUE.equals(this.infoUsuarioBean.getRolGestor())
                || Boolean.TRUE.equals(this.infoUsuarioBean.getRolGestorExterno())
                || Boolean.TRUE.equals(this.infoUsuarioBean.getRolAuditor())) {
            return false;
        }
        // gestor excepcional (de concesion o de JCT): solo descarga
        ConvocatoriaDTO convocatoria = this.convocatoriasBean.getConvocatoriaDTO();
        return convocatoria == null
                || (!convocatoria.isEsGestorConcesion() && !convocatoria.isEsGestorJCT());
    }

    /**
     * VMM 01/12/26 MD-3320: hay algun envio (padre o hijo, sin baja) del tramite Concesion (413) en la
     * convocatoria. Una consulta por peticion; si falla se considera enviado para no dejar sustituir.
     */
    public boolean isEnvioConcesionRealizado() {
        if (this.idConvocatoria == null) {
            return false;
        }
        if (!this.idConvocatoria.equals(this.idConvocatoriaEnvioConcesionConsultada)) {
            this.idConvocatoriaEnvioConcesionConsultada = this.idConvocatoria;
            try {
                this.envioConcesionRealizado = this.documentoPtfrService
                        .existeEnvioConcesionConvocatoria(this.idConvocatoria);
            } catch (ServiceException e) {
                log.error("MD-3320 error consultando los envios de Concesion de la convocatoria "
                        + this.idConvocatoria, e);
                this.envioConcesionRealizado = Boolean.TRUE;
            }
        }
        return Boolean.TRUE.equals(this.envioConcesionRealizado);
    }

    /** VMM 01/12/26 MD-3320: abre el dialogo de subida de la Notificacion */
    public void subirNotificacionConcesionDialog() {
        this.archivoNotificacionConcesion = null;
        this.mostrarMensajeElegirFichero = Boolean.FALSE;
        if (!this.habilitarSubirNotificacionConcesion()) {
            this.mostrarMotivoNoSubirNotificacionConcesion();
            return;
        }
        PrimefacesUtils.mostrarPopupPF("dialogSubirNotificacionConcesion");
    }

    /** VMM 01/12/26 MD-3320: cierra el dialogo de subida de la Notificacion */
    public void cerrarSubirNotificacionConcesionDialog() {
        this.archivoNotificacionConcesion = null;
        this.mostrarMensajeElegirFichero = Boolean.FALSE;
        PrimefacesUtils.ocultarPopupPF("dialogSubirNotificacionConcesion");
    }

    /** VMM 01/12/26 MD-3320: mensaje de por que no se puede subir la Notificacion */
    private void mostrarMotivoNoSubirNotificacionConcesion() {
        if (this.isEnvioConcesionRealizado()) {
            AtlasMessageUtils.addErrorMessageFromBundle("resolucion.concesion.notificacion.enviada");
        } else {
            AtlasMessageUtils.addErrorMessageFromBundle("resolucion.concesion.notificacion.perfil");
        }
    }

    /** VMM 01/12/26 MD-3320: guarda la Notificacion (tipo 307) */
    public void cargarFicheroNotificacionConcesion() {
        this.guardarDocumentoComunConcesion(this.archivoNotificacionConcesion,
                Constantes.TipoDocumento.NOTIFICACION_CONCESION, "dialogSubirNotificacionConcesion");
    }

    // ---- MD-3320 punto 4: Resolucion definitiva firmada (tipo 304). No va a Portafirmas: se adjunta a la
    // notificacion en NOTE. Mismas reglas de perfiles y disponibilidad que la Notificacion.

    /** VMM 01/12/26 MD-3320: mismas reglas que la Notificacion */
    public boolean habilitarSubirResolucionFirmadaConcesion() {
        return this.habilitarSubirNotificacionConcesion();
    }

    /** VMM 01/12/26 MD-3320: abre el dialogo de subida de la Resolucion definitiva firmada */
    public void subirResolucionFirmadaConcesionDialog() {
        this.archivoResolucionFirmadaConcesion = null;
        this.mostrarMensajeElegirFichero = Boolean.FALSE;
        if (!this.habilitarSubirResolucionFirmadaConcesion()) {
            this.mostrarMotivoNoSubirNotificacionConcesion();
            return;
        }
        PrimefacesUtils.mostrarPopupPF("dialogSubirResolucionFirmadaConcesion");
    }

    /** VMM 01/12/26 MD-3320: cierra el dialogo de subida de la Resolucion definitiva firmada */
    public void cerrarSubirResolucionFirmadaConcesionDialog() {
        this.archivoResolucionFirmadaConcesion = null;
        this.mostrarMensajeElegirFichero = Boolean.FALSE;
        PrimefacesUtils.ocultarPopupPF("dialogSubirResolucionFirmadaConcesion");
    }

    /** VMM 01/12/26 MD-3320: guarda la Resolucion definitiva firmada (tipo 304) */
    public void cargarFicheroResolucionFirmadaConcesion() {
        this.guardarDocumentoComunConcesion(this.archivoResolucionFirmadaConcesion,
                Constantes.TipoDocumento.RESOLUCION_DEFINITIVA, "dialogSubirResolucionFirmadaConcesion");
    }

    /** VMM 01/12/26 MD-3320: descarga disponible para todos los perfiles si existe el documento */
    public boolean habilitarDescargarResolucionFirmadaConcesion() {
        ExpedienteDocDTO documento = this.getDocumentoComunConcesion(Constantes.TipoDocumento.RESOLUCION_DEFINITIVA);
        return documento != null && documento.getCdFica() != null;
    }

    /** VMM 01/12/26 MD-3320: descarga la Resolucion definitiva firmada */
    public void descargarResolucionFirmadaConcesion() {
        this.descargarDocumentoResolucion(
                this.getDocumentoComunConcesion(Constantes.TipoDocumento.RESOLUCION_DEFINITIVA));
    }

    /**
     * VMM 01/12/26 MD-3320: sube a FICA una sola vez el PDF del tipo indicado (Notificacion 307 o Resolucion
     * definitiva firmada 304, tramite Concesion 413) y lo asocia (mismo CD_FICA) a todos los expedientes de
     * los listados Concedidos y Denegados. Si ya existia se sustituye. Valida perfil y envios en el bean.
     */
    private void guardarDocumentoComunConcesion(UploadedFile archivo, Integer nmTipoDocumento,
            String dialogo) {
        if (!this.habilitarSubirNotificacionConcesion()) {
            this.mostrarMotivoNoSubirNotificacionConcesion();
            return;
        }
        if (archivo == null || archivo.getFileName() == null || archivo.getFileName().isEmpty()) {
            this.mostrarMensajeElegirFichero = Boolean.TRUE;
            PrimefacesUtils.mostrarPopupPF(dialogo);
            return;
        }
        if (!"pdf".equalsIgnoreCase(FilenameUtils.getExtension(archivo.getFileName()))
                || archivo.getSize() == 0) {
            AtlasMessageUtils.addErrorMessageFromBundle("resolucion.concesion.notificacion.pdf");
            PrimefacesUtils.mostrarPopupPF(dialogo);
            return;
        }
        try {
            List<ResolucionConcesionDTO> expedientes = new ArrayList<>(this.listadoOrdenConcesionConcedidos());
            expedientes.addAll(this.listadoOrdenConcesionDenegados());
            if (expedientes.isEmpty()) {
                AtlasMessageUtils.addErrorMessageFromBundle("resolucion.concesion.notificacion.sin.expedientes");
                return;
            }
            byte[] contenido;
            try (InputStream entrada = archivo.getInputstream()) {
                contenido = IOUtils.toByteArray(entrada);
            }
            if (contenido.length == 0) {
                AtlasMessageUtils.addErrorMessageFromBundle("resolucion.concesion.notificacion.pdf");
                PrimefacesUtils.mostrarPopupPF(dialogo);
                return;
            }
            Integer idTipoDocumento = this.utilConstantes.getGlobalCatalogosValores().get(nmTipoDocumento);
            Integer idTramite = this.utilConstantes.getGlobalCatalogosValores()
                    .get(Constantes.Tramite.CONCESION);
            if (idTipoDocumento == null || idTramite == null) {
                throw new ServiceException(Constantes.Error.ERROR_VALORES_ENT);
            }
            CatalogosValoresDTO tipoDocumentoDTO = this.catalogosValoresService.buscarId(idTipoDocumento);
            CatalogosValoresDTO tramiteDTO = this.catalogosValoresService.buscarId(idTramite);
            CatalogosValoresDTO estadoDTO = this.catalogosValoresService.buscarId(this.utilConstantes
                    .getGlobalCatalogosValores().get(Constantes.EstadoDocumento.REVISION_OK));
            String usuario = UserUtils.getUserName().toUpperCase();

            FicaMetadatos metadatos = new FicaMetadatos();
            metadatos.setNombreFichero(archivo.getFileName());
            metadatos.setFechaFichero(new Date());
            metadatos.setExtension(Constantes.Extensiones.PDF);
            metadatos.setUsuario(usuario);
            metadatos.setEncriptar(false);

            // subida fisica unica a FICA; el documento se asocia al primer expediente
            ExpedienteDocDTO docFica = new ExpedienteDocDTO();
            docFica.setExpedienteDTO(this.expedienteService.buscarIdSimple(
                    expedientes.get(0).getIdExpediente(), Boolean.FALSE));
            docFica.setTipoDocumentoDTO(tipoDocumentoDTO);
            docFica.setTramiteDTO(tramiteDTO);
            docFica.setEstadoDTO(estadoDTO);
            docFica.setFicaMetadatos(metadatos);
            docFica.setContenidoFichero(contenido);
            docFica = this.expedienteDocService.subirDocumentoFica(docFica);
            Integer cdFica = docFica.getCdFica();

            for (ResolucionConcesionDTO elemento : expedientes) {
                Integer idExpediente = elemento.getIdExpediente();
                // si ya tenia el documento se reutiliza la fila (sustitucion)
                ExpedienteDocDTO documento = this.getDocumentoResolucionProvisional(idExpediente,
                        idTipoDocumento, idTramite);
                if (documento == null) {
                    documento = new ExpedienteDocDTO();
                }
                documento.setExpedienteDTO(this.expedienteService.buscarIdSimple(idExpediente, Boolean.FALSE));
                documento.setTipoDocumentoDTO(tipoDocumentoDTO);
                documento.setTramiteDTO(tramiteDTO);
                documento.setEstadoDTO(estadoDTO);
                documento.setFicaMetadatos(metadatos);
                documento.setCdFica(cdFica);
                this.expedienteDocService.guardarConHistorico(documento, usuario);
            }
            AtlasMessageUtils.addInfoMessageFromBundle(ConstantesWeb.Mensajes.DOCUMENTO_MENSAJE_SUBIDA_OK);
            this.archivoNotificacionConcesion = null;
            this.archivoResolucionFirmadaConcesion = null;
            this.mostrarMensajeElegirFichero = Boolean.FALSE;
            PrimefacesUtils.ocultarPopupPF(dialogo);
        } catch (ServiceException | IOException e) {
            AtlasMessageUtils.addErrorMessageFromBundle(ConstantesWeb.Mensajes.DOCUMENTO_MENSAJE_SUBIDA_KO);
            log.error("MD-3320 error subiendo el documento " + nmTipoDocumento + " de concesion: "
                    + e.getMessage(), e);
        }
    }

    /** VMM 01/12/26 MD-3320: la descarga esta disponible para todos los perfiles si existe la Notificacion */
    public boolean habilitarDescargarNotificacionConcesion() {
        ExpedienteDocDTO documento = this.getDocumentoComunConcesion(Constantes.TipoDocumento.NOTIFICACION_CONCESION);
        return documento != null && documento.getCdFica() != null;
    }

    /** VMM 01/12/26 MD-3320: descarga la Notificacion de concesion */
    public void descargarNotificacionConcesion() {
        this.descargarDocumentoResolucion(
                this.getDocumentoComunConcesion(Constantes.TipoDocumento.NOTIFICACION_CONCESION));
    }

    /**
     * VMM 01/12/26 MD-3320: documento comun (tipo indicado, tramite Concesion 413) mas reciente de la
     * convocatoria
     */
    private ExpedienteDocDTO getDocumentoComunConcesion(Integer nmTipoDocumento) {
        Integer idTipoDocumento = this.utilConstantes.getGlobalCatalogosValores().get(nmTipoDocumento);
        if (this.idConvocatoria == null || idTipoDocumento == null) {
            return null;
        }
        try {
            List<AtlasFilter> filtros = new ArrayList<>();
            filtros.add(new AtlasFilter(Constantes.Filtro.FILTRO_FCBAJA, Operador.NULL));
            filtros.add(new AtlasFilter(Constantes.Filtro.FILTRO_COMPONENTE_TIPO_DOCUMENTO,
                    idTipoDocumento, Operador.EQUALS));
            filtros.add(new AtlasFilter(Constantes.Filtro.FILTRO_TRAMITE,
                    this.utilConstantes.getGlobalCatalogosValores().get(Constantes.Tramite.CONCESION),
                    Operador.EQUALS));
            filtros.add(new AtlasFilter("expediente.solicitud.convocatoria.idConvocatoria",
                    this.idConvocatoria, Operador.EQUALS));
            filtros.add(new AtlasFilter("expediente.fcBajaFila", Operador.NULL));
            List<AtlasSort> orden = new ArrayList<>();
            orden.add(new AtlasSort(Constantes.Filtro.FILTRO_FECHA_ALTA, false));
            List<ExpedienteDocDTO> documentos = this.expedienteDocService.buscar(0, 1, filtros, orden);
            return documentos.isEmpty() ? null : documentos.get(0);
        } catch (ServiceException e) {
            log.error(e.getMessage(), e);
            return null;
        }
    }

    // =========================================================================
    // VMM 01/12/26 MD-3320 punto 6: boton "Enviar a la cola de Portafirmas" (tramite Concesion 413)
    // =========================================================================

    /**
     * VMM 01/12/26 MD-3320: habilitado si el perfil puede (Gestor asignado, Administrador, Superadministrador;
     * no Auditor, Gestor externo ni gestores excepcionales), no es modo consulta, estan subidos los dos
     * documentos, hay expedientes con concesion 262/263, no hay envios del 413 y la convocatoria no esta
     * Resuelta (152).
     */
    public boolean habilitarEnviarColaPortafirmasConcesion() {
        return this.habilitarSubirNotificacionConcesion() // perfil, modo consulta y sin envios 413
                && !this.isConvocatoriaResuelta()
                && this.documentosComunesConcesionSubidos()
                && !this.listadoPendientesEnvioConcesion().isEmpty();
    }

    /** VMM 01/12/26 MD-3320: la convocatoria esta Resuelta (152) */
    private boolean isConvocatoriaResuelta() {
        ConvocatoriaDTO convocatoria = this.convocatoriasBean.getConvocatoriaDTO();
        Integer idResuelta = this.utilConstantes.getGlobalCatalogosValores()
                .get(Constantes.EstadoConvocatoria.RESUELTA);
        return convocatoria != null && convocatoria.getIdEstado() != null && idResuelta != null
                && idResuelta.equals(convocatoria.getIdEstado().getIdValor());
    }

    /** VMM 01/12/26 MD-3320: estan subidas la Notificacion (307) y la Resolucion definitiva firmada (304) */
    private boolean documentosComunesConcesionSubidos() {
        return this.habilitarDescargarNotificacionConcesion() && this.habilitarDescargarResolucionFirmadaConcesion();
    }

    /** VMM 01/12/26 MD-3320: expedientes pendientes de envio: 253 con concesion 262 y 254 con concesion 263 */
    private List<ResolucionConcesionDTO> listadoPendientesEnvioConcesion() {
        List<ResolucionConcesionDTO> pendientes = new ArrayList<>(this.listadoOrdenConcesion(
                Constantes.EstadoExpediente.PROPUESTA_RESOLUCION_CONCEDIDO_DEFINITIVO,
                Constantes.EstadoExpediente.PENDIENTE_PROPUESTA_RESOLUCION_CONCESION_CONCEDIDO_DEFINITIVO));
        pendientes.addAll(this.listadoOrdenConcesion(
                Constantes.EstadoExpediente.PROPUESTA_RESOLUCION_DENEGADO_DEFINITIVO,
                Constantes.EstadoExpediente.PENDIENTE_PROPUESTA_RESOLUCION_CONCESION_DENEGADO_DEFINITIVO));
        return pendientes;
    }

    /**
     * VMM 01/12/26 MD-3320: al pulsar el boton se comprueba que esten los dos documentos y se pide
     * confirmacion.
     */
    public void confirmarEnviarColaPortafirmasConcesion() {
        if (!this.documentosComunesConcesionSubidos()) {
            AtlasMessageUtils.addErrorMessageFromBundle("resolucion.concesion.enviar.faltan.documentos");
            return;
        }
        if (!this.habilitarEnviarColaPortafirmasConcesion()) {
            AtlasMessageUtils.addErrorMessageFromBundle(ConstantesWeb.Err.ERROR_ENVIAR_PORTAFIRMA);
            return;
        }
        PrimefacesUtils.mostrarPopupPF("confirmEnviarColaPortafirmasConcesion");
    }

    /**
     * VMM 01/12/26 MD-3320: envia a la cola de Portafirmas en una unica transaccion (ver
     * DocumentoPtfrService.enviarResolucionConcesionConjunta). Si falla no se graba nada.
     */
    public void enviarColaPortafirmasConcesion() {
        PrimefacesUtils.ocultarPopupPF("confirmEnviarColaPortafirmasConcesion");
        if (!this.documentosComunesConcesionSubidos()) {
            AtlasMessageUtils.addErrorMessageFromBundle("resolucion.concesion.enviar.faltan.documentos");
            return;
        }
        if (!this.habilitarEnviarColaPortafirmasConcesion()) {
            AtlasMessageUtils.addErrorMessageFromBundle(ConstantesWeb.Err.ERROR_ENVIAR_PORTAFIRMA);
            return;
        }
        List<String> listMensajesError = new ArrayList<>();
        try {
            ExpedienteDocDTO notificacion = this.getDocumentoComunConcesion(
                    Constantes.TipoDocumento.NOTIFICACION_CONCESION);
            FicaFichero fichero = this.ficaService.recuperar(notificacion.getCdFica());
            int enviados = this.documentoPtfrService.enviarResolucionConcesionConjunta(this.idConvocatoria,
                    fichero.getDatosFichero(), UserUtils.getUserName().toUpperCase(), listMensajesError);
            AtlasMessageUtils.addInfoMessage("Se han enviado " + enviados + " expedientes a la cola de Portafirmas");
        } catch (ServiceException e) {
            log.error("MD-3320 error en el envio conjunto de concesion de la convocatoria "
                    + this.idConvocatoria, e);
            if (!listMensajesError.isEmpty()) {
                // mismo mensaje que al resolver: que solapa de saii_administracion hay que corregir
                AtlasMessageUtils.addErrorMessage("Debe ir al módulo de SAII_ADMINISTRACIÓN solapa: ");
                Collections.sort(listMensajesError);
                for (String mensaje : listMensajesError) {
                    AtlasMessageUtils.addErrorMessage(mensaje);
                }
            } else if (Constantes.Error.CODIGO_EXCEPTION_PERSONALIZADA.equals(e.getKeyExcepcion())) {
                AtlasMessageUtils.addErrorMessage(e.getMessage());
            } else {
                AtlasMessageUtils.addErrorMessageFromBundle(ConstantesWeb.Err.ERROR_ENVIAR_PORTAFIRMA);
            }
        } finally {
            // se vuelve a consultar si hay envios del 413 al pintar
            this.idConvocatoriaEnvioConcesionConsultada = null;
        }
    }

    /**
     * Abre el diálogo de subida de la resolución individual de exclusión.
     */
    public void subirResolucionExclusionDialog() {
        this.archivoResolucionExclusion = null;
        this.mostrarMensajeElegirFichero = Boolean.FALSE;
        PrimefacesUtils.mostrarPopupPF("dialogSubirResolucionExclusion");
    }

    /**
     * Cierra el diálogo de subida de la resolución individual de exclusión.
     */
    public void cerrarSubirResolucionExclusionDialog() {
        this.archivoResolucionExclusion = null;
        this.mostrarMensajeElegirFichero = Boolean.FALSE;
        PrimefacesUtils.ocultarPopupPF("dialogSubirResolucionExclusion");
    }

    /**
     * Abre el diálogo de subida de la resolución individual de desistimiento.
     */
    public void subirResolucionDesistimientoDialog() {
        this.archivoResolucionDesistimiento = null;
        this.mostrarMensajeElegirFichero = Boolean.FALSE;
        PrimefacesUtils.mostrarPopupPF("dialogSubirResolucionDesistimiento");
    }

    /**
     * Cierra el diálogo de subida de la resolución individual de desistimiento.
     */
    public void cerrarSubirResolucionDesistimientoDialog() {
        this.archivoResolucionDesistimiento = null;
        this.mostrarMensajeElegirFichero = Boolean.FALSE;
        PrimefacesUtils.ocultarPopupPF("dialogSubirResolucionDesistimiento");
    }

    /**
     * Actualiza el tipo de resolución seleccionado al cambiar entre resolución
     * conjunta e individual.
     */
    public void cambiarTipoResolucionExclusionDesistimiento(AjaxBehaviorEvent event) {
        UIInput selector = (UIInput) event.getComponent();
        if (!this.isModoResolucionExclusionDesistimientoBloqueado()) {
            this.resolucionExclusionDesistimientoConjunta = Boolean.TRUE
                    .equals(selector.getValue());
        }
        // Descarta el valor local del componente para pintar el modo efectivo del modelo.
        selector.resetValue();
    }

    /** Recupera el modo enviado, con prioridad sobre el valor restaurado por guardarEstado. */
    public Boolean getResolucionExclusionDesistimientoConjunta() {
        this.consultarEnviosResolucion();
        if (this.idConvocatoria == null || this.errorConsultaEnviosResolucion
                || this.isEnviosResolucionIncompatibles()) {
            return null;
        }
        if (this.tramitesResolucionEnviados.contains(
                Constantes.Tramite.RESOLUCION_EXCLUSION_DESISTIMIENTO_CONJUNTO)) {
            return Boolean.TRUE;
        }
        if (!this.tramitesResolucionEnviados.isEmpty()) {
            return Boolean.FALSE;
        }
        return this.resolucionExclusionDesistimientoConjunta;
    }

    /** No se guarda en la vista: cada nueva petición recupera los datos persistidos. */
    private void consultarEnviosResolucion() {
        if (this.idConvocatoria == null
                || this.idConvocatoria.equals(this.idConvocatoriaEnviosConsultados)) {
            return;
        }
        this.idConvocatoriaEnviosConsultados = this.idConvocatoria;
        this.errorConsultaEnviosResolucion = false;
        this.tramitesResolucionEnviados = new ArrayList<>();
        try {
            this.tramitesResolucionEnviados = this.documentoPtfrService
                    .obtenerTramitesResolucionEnviados(this.idConvocatoria);
        } catch (ServiceException e) {
            this.errorConsultaEnviosResolucion = true;
            log.error("Error consultando los envíos de resolución de la convocatoria "
                    + this.idConvocatoria, e);
        }
    }

    /** No elige un modo cuando hay peticiones activas individuales y conjuntas. */
    public boolean isEnviosResolucionIncompatibles() {
        this.consultarEnviosResolucion();
        return this.tramitesResolucionEnviados != null
                && this.tramitesResolucionEnviados.contains(
                        Constantes.Tramite.RESOLUCION_EXCLUSION_DESISTIMIENTO_CONJUNTO)
                && (this.tramitesResolucionEnviados.contains(Constantes.Tramite.EXCLUSION)
                        || this.tramitesResolucionEnviados.contains(Constantes.Tramite.DESISTIMIENTO));
    }

    /** Impide cambiar el modo enviado y bloquea la selección si no se puede determinar. */
    public boolean isModoResolucionExclusionDesistimientoBloqueado() {
        this.consultarEnviosResolucion();
        return this.idConvocatoria == null || this.errorConsultaEnviosResolucion
                || !this.tramitesResolucionEnviados.isEmpty();
    }

    public boolean isErrorConsultaEnviosResolucion() {
        this.consultarEnviosResolucion();
        return this.errorConsultaEnviosResolucion;
    }

    /**
     * Indica si se pueden utilizar los botones de las resoluciones individuales.
     *
     * @return true cuando se ha seleccionado la resolución individual
     */
    public boolean habilitarBotonesResolucionIndividual() {
        return Boolean.FALSE.equals(this.getResolucionExclusionDesistimientoConjunta());
    }

    /**
     * Indica si se puede subir una resolución definitiva individual o conjunta.
     *
     * @param tramite constante del trámite individual o conjunto
     * @param esModoConsulta indica si la convocatoria está en modo consulta
     * @return true cuando el botón debe estar habilitado
     */
    public boolean habilitarBotonSubirResolucionDefinitiva(Integer tramite,
            Boolean esModoConsulta) {
        boolean modoCorrecto = Constantes.Tramite.RESOLUCION_EXCLUSION_DESISTIMIENTO_CONJUNTO.equals(tramite)
                ? Boolean.TRUE.equals(this.getResolucionExclusionDesistimientoConjunta())
                : this.habilitarBotonesResolucionIndividual();
        if (!modoCorrecto || Boolean.TRUE.equals(esModoConsulta)) {
            return false;
        }
        boolean hayProvisionales = this.hayProvisionalesResolucion(tramite);
        if (hayProvisionales) {
            return false;
        }
        try {
            Integer idTramite = this.utilConstantes.getGlobalCatalogosValores().get(tramite);
            List<ResolucionExclusionDesistimientoDTO> expedientes =
                    this.obtenerExpedientesResolucionDefinitiva(tramite);
            for (ResolucionExclusionDesistimientoDTO elemento : expedientes) {
                Boolean existePeticionActiva = this.documentoPtfrService
                        .consultarDocumentoPortafirmaPorTramite(elemento.getIdExpediente(), idTramite);
                if (Boolean.FALSE.equals(existePeticionActiva)) {
                    return true;
                }
            }
        } catch (ServiceException e) {
            log.error(e.getMessage(), e);
        }
        return false;
    }
    
    /** Bloquea el trámite correspondiente y ambos estados en la resolución conjunta. */
    private boolean hayProvisionalesResolucion(Integer tramite) {
        boolean hayExcluidos = this.isHayExcluidosProvisionales();
        boolean hayDesistidos = this.isHayDesistidosProvisionales();
        if (this.errorConsultaProvisionalesResolucion) {
            return true;
        }
        if (Constantes.Tramite.RESOLUCION_EXCLUSION_DESISTIMIENTO_CONJUNTO.equals(tramite)) {
            return hayExcluidos || hayDesistidos;
        }
        return Constantes.Tramite.EXCLUSION.equals(tramite) ? hayExcluidos : hayDesistidos;
    }

    /** Indica si se puede subir la resolución individual de exclusión. */
    public boolean habilitarBotonSubirResolucionExclusion(Boolean esModoConsulta) {
        return this.habilitarBotonSubirResolucionDefinitiva(Constantes.Tramite.EXCLUSION,
                esModoConsulta);
    }

    /** Indica si se puede descargar la resolución individual de exclusión. */
    public boolean habilitarBotonDescargarResolucionExclusion() {
        return this.habilitarBotonesResolucionIndividual()
                && this.existeResolucionDefinitiva(Constantes.Tramite.EXCLUSION);
    }

    /** Indica si se puede subir la resolución individual de desistimiento. */
    public boolean habilitarBotonSubirResolucionDesistimiento(Boolean esModoConsulta) {
        return this.habilitarBotonSubirResolucionDefinitiva(Constantes.Tramite.DESISTIMIENTO,
                esModoConsulta);
    }

    /** Indica si se puede descargar la resolución individual de desistimiento. */
    public boolean habilitarBotonDescargarResolucionDesistimiento() {
        return this.habilitarBotonesResolucionIndividual()
                && this.existeResolucionDefinitiva(Constantes.Tramite.DESISTIMIENTO);
    }
    
    /** Envía a Portafirmas la resolución individual de desistimiento. */
    public void enviarResolucionDesistimientoPortafirmas() {
        this.enviarResolucionDefinitivaPortafirmas(Constantes.Tramite.DESISTIMIENTO);
    }

    /** 
     * Indica si se puede enviar una resolución individual o conjunta a Portafirmas. 
     */
    public boolean habilitarEnviarResolucionDefinitivaPortafirmas(Integer tramite,
            Boolean esModoConsulta) {
        boolean modoCorrecto;
        if (Constantes.Tramite.RESOLUCION_EXCLUSION_DESISTIMIENTO_CONJUNTO.equals(tramite)) {
            modoCorrecto = Boolean.TRUE.equals(this.getResolucionExclusionDesistimientoConjunta());
        } else {
            modoCorrecto = this.habilitarBotonesResolucionIndividual();
        }
        if (!modoCorrecto || Boolean.TRUE.equals(esModoConsulta)
                || Boolean.TRUE.equals(this.infoUsuarioBean.getRolGestorExterno())) {
            return false;
        }
        try {
            List<ResolucionExclusionDesistimientoDTO> expedientes =
                    this.obtenerExpedientesResolucionDefinitiva(tramite);
            Integer idTramite = this.utilConstantes.getGlobalCatalogosValores().get(tramite);
            for (ResolucionExclusionDesistimientoDTO expediente : expedientes) {
                Integer idExpediente = expediente.getIdExpediente();
                ExpedienteDocDTO documento = this.getDocumentoResolucionDefinitiva(tramite,
                        idExpediente);
                if (documento == null || documento.getCdFica() == null) {
                    continue;
                }
                Boolean existePeticionActiva = this.documentoPtfrService
                        .consultarDocumentoPortafirmaPorTramite(idExpediente, idTramite);
                if (Boolean.FALSE.equals(existePeticionActiva)) {
                    return true;
                }
            }
        } catch (ServiceException e) {
            log.error(e.getMessage(), e);
        }
        return false;
    }
    
    /**
     * Encola las resoluciones de concesión pendientes y agrupa las peticiones creadas.
     */
    private void enviarResolucionConcesionPortafirmasValidada() {
        try {
            Integer tramite = Constantes.Tramite.CONCESION_DEFINITIVA;
            if (this.convocatoriaDTO == null) {
                this.convocatoriaDTO = this.convocatoriaService.buscarId(this.idConvocatoria);
            }
            Integer idTramite = this.utilConstantes.getGlobalCatalogosValores().get(tramite);
            int insertados = 0;
            Integer idDocPtfrPadre = 0;
            boolean error = false;
            for (ResolucionConcesionDTO elemento
                    : this.obtenerExpedientesPendientesResolucionConcesion()) {
                Integer idExpediente = elemento.getIdExpediente();
                try {
                    if (this.documentoPtfrService.consultarDocumentoPortafirmaPorTramite(
                            idExpediente, idTramite)) {
                        continue;
                    }
                    ExpedienteDocDTO documento = this.getDocumentoResolucionConcesion(idExpediente);
                    if (documento == null || documento.getCdFica() == null) {
                        error = true;
                        continue;
                    }
                    FicaFichero fichero = this.ficaService.recuperar(documento.getCdFica());
                    Integer idDocumentoPtfr;
                    idDocumentoPtfr = this.documentoPtfrService.enviarResolucionConcesionDefinitiva(
                            this.convocatoriaDTO, documento.getIdExpedienteDoc(),
                            fichero.getDatosFichero(), idDocPtfrPadre,
                            UserUtils.getUserName().toUpperCase());
                    if (idDocumentoPtfr != null) {
                        if (idDocPtfrPadre == 0) {
                            idDocPtfrPadre = idDocumentoPtfr;
                        }
                        insertados++;
                    }
                } catch (ServiceException e) {
                    log.error(ConstantesWeb.Err.ERROR_ENVIAR_PORTAFIRMA, e);
                    error = true;
                }
            }
            if (insertados > 0 && !error) {
                AtlasMessageUtils.addInfoMessageFromBundle(
                        ConstantesWeb.Mensajes.ENVIO_COLA_PORTAFIRMAS_CORRECTO);
            } else if (error) {
                AtlasMessageUtils.addErrorMessageFromBundle(ConstantesWeb.Err.ERROR_ENVIAR_PORTAFIRMA);
            }
        } catch (ServiceException e) {
            log.error(ConstantesWeb.Err.ERROR_ENVIAR_PORTAFIRMA, e);
            AtlasMessageUtils.addErrorMessageFromBundle(ConstantesWeb.Err.ERROR_ENVIAR_PORTAFIRMA);
        }
    }

    public boolean habilitarEnviarResolucionExclusionPortafirmas(Boolean esModoConsulta) {
        return this.habilitarEnviarResolucionDefinitivaPortafirmas(Constantes.Tramite.EXCLUSION,
                esModoConsulta);
    }

    /** Envía a Portafirmas la resolución individual de exclusión. */
    public void enviarResolucionExclusionPortafirmas() {
        this.enviarResolucionDefinitivaPortafirmas(Constantes.Tramite.EXCLUSION);
    }

    public boolean habilitarEnviarResolucionDesistimientoPortafirmas(Boolean esModoConsulta) {
        return this.habilitarEnviarResolucionDefinitivaPortafirmas(Constantes.Tramite.DESISTIMIENTO,
                esModoConsulta);
    }

    private void enviarResolucionDefinitivaPortafirmas(Integer tramite) {
        try {
            this.validarModoResolucionSeleccionado(tramite);
            if (!this.habilitarEnviarResolucionDefinitivaPortafirmas(tramite,
                    this.convocatoriasBean.isModoConsulta())) {
                throw new ServiceException(Constantes.Error.ERROR_VALORES_ENT);
            }
            if (this.convocatoriaDTO == null) {
                this.convocatoriaDTO = this.convocatoriaService.buscarId(this.idConvocatoria);
            }
            Integer idTramite = this.utilConstantes.getGlobalCatalogosValores().get(tramite);
            int insertados = 0;
            Integer idDocPtfrPadre = 0;
            boolean error = false;
            for (ResolucionExclusionDesistimientoDTO elemento
                    : this.obtenerExpedientesResolucionDefinitiva(tramite)) {
                Integer idExpediente = elemento.getIdExpediente();
                try {
                    if (this.documentoPtfrService.consultarDocumentoPortafirmaPorTramite(
                            idExpediente, idTramite)) {
                        continue;
                    }
                    ExpedienteDocDTO documento = this.getDocumentoResolucionDefinitiva(tramite,
                            idExpediente);
                    if (documento == null || documento.getCdFica() == null) {
                        error = true;
                        continue;
                    }
                    FicaFichero fichero = this.ficaService.recuperar(documento.getCdFica());
                    Integer idDocumentoPtfr;
                    if (Constantes.Tramite.RESOLUCION_EXCLUSION_DESISTIMIENTO_CONJUNTO.equals(tramite)) {
                        idDocumentoPtfr = this.documentoPtfrService.enviarResolucionConjuntaDefinitiva(
                                this.convocatoriaDTO, documento.getIdExpedienteDoc(),
                                fichero.getDatosFichero(), idDocPtfrPadre,
                                UserUtils.getUserName().toUpperCase());
                    } else {
                        idDocumentoPtfr = this.documentoPtfrService.enviarResolucionIndividualDefinitiva(
                                this.convocatoriaDTO, documento.getIdExpedienteDoc(), tramite,
                                fichero.getDatosFichero(), idDocPtfrPadre,
                                UserUtils.getUserName().toUpperCase());
                    }
                    if (idDocumentoPtfr != null) {
                        if (idDocPtfrPadre == 0) {
                            idDocPtfrPadre = idDocumentoPtfr;
                        }
                        insertados++;
                    }
                } catch (ServiceException e) {
                    log.error(ConstantesWeb.Err.ERROR_ENVIAR_PORTAFIRMA, e);
                    error = true;
                }
            }
            if (insertados > 0 && !error) {
                AtlasMessageUtils.addInfoMessageFromBundle(
                        ConstantesWeb.Mensajes.ENVIO_COLA_PORTAFIRMAS_CORRECTO);
            } else if (error) {
                AtlasMessageUtils.addErrorMessageFromBundle(ConstantesWeb.Err.ERROR_ENVIAR_PORTAFIRMA);
            }
        } catch (ServiceException e) {
            log.error(ConstantesWeb.Err.ERROR_ENVIAR_PORTAFIRMA, e);
            AtlasMessageUtils.addErrorMessageFromBundle(ConstantesWeb.Err.ERROR_ENVIAR_PORTAFIRMA);
        } finally {
            // También tras un fallo parcial: el modo depende de lo que haya quedado registrado.
            this.idConvocatoriaEnviosConsultados = null;
        }
    }

    /**
     * Reconsulta antes de actuar para no aceptar un modo incompatible desde una vista antigua.
     */
    private void validarModoResolucionSeleccionado(Integer tramite) throws ServiceException {
        if (Constantes.Tramite.CONCESION_DEFINITIVA.equals(tramite)) {
            if (Boolean.FALSE.equals(this.permitirModificarResolucionConcesion())) {
                throw new ServiceException(Constantes.Error.ERROR_VALORES_ENT);
            }
            return;
        }
        if ((Boolean.FALSE.equals(Constantes.Tramite.EXCLUSION.equals(tramite))
                && Boolean.FALSE.equals(Constantes.Tramite.DESISTIMIENTO.equals(tramite))
                && Boolean.FALSE.equals(Constantes.Tramite.RESOLUCION_EXCLUSION_DESISTIMIENTO_CONJUNTO.equals(tramite)))
                || Boolean.TRUE.equals(this.convocatoriasBean.isModoConsulta())) {
            throw new ServiceException(Constantes.Error.ERROR_VALORES_ENT);
        }
        this.idConvocatoriaEnviosConsultados = null;
        Boolean conjunta = this.getResolucionExclusionDesistimientoConjunta();
        boolean envioConjunto = Constantes.Tramite.RESOLUCION_EXCLUSION_DESISTIMIENTO_CONJUNTO
                .equals(tramite);
        if (conjunta == null || conjunta.booleanValue() != envioConjunto) {
            throw new ServiceException(
                    "El modo de resolución no coincide con la selección o con los envíos registrados en la convocatoria.");
        }
    }
    
    /**
     * Obtiene los concedidos definitivos aceptados sin petición activa del trámite.
     */
    private List<ResolucionConcesionDTO> obtenerExpedientesPendientesResolucionConcesion()
            throws ServiceException {
        List<ResolucionConcesionDTO> resultado = new ArrayList<>();
        if (this.idConvocatoria == null) {
            return resultado;
        }
        Integer idEstado = this.utilConstantes.getGlobalCatalogosValores()
                .get(Constantes.EstadoExpediente.CONCEDIDO_DEFINITIVO);
        Integer idTramite = this.utilConstantes.getGlobalCatalogosValores()
                .get(Constantes.Tramite.CONCESION_DEFINITIVA);
        if (idEstado == null || idTramite == null) {
            return resultado;
        }
        for (ResolucionConcesionDTO expediente : this.expedienteDAO
                .listaResolucionConcesion(this.idConvocatoria, Collections.singletonList(idEstado))) {
            if (Boolean.FALSE.equals(this.documentoPtfrService
                    .consultarDocumentoPortafirmaPorTramite(expediente.getIdExpediente(), idTramite))) {
                resultado.add(expediente);
            }
        }
        return resultado;
    }

    private List<ResolucionExclusionDesistimientoDTO> obtenerExpedientesResolucionDefinitiva(
            Integer tramite) {
        if (Constantes.Tramite.RESOLUCION_EXCLUSION_DESISTIMIENTO_CONJUNTO.equals(tramite)) {
            List<ResolucionExclusionDesistimientoDTO> expedientes = new ArrayList<>(
                    this.obtenerExpedientesResolucionDefinitiva(Constantes.Tramite.EXCLUSION));
            expedientes.addAll(this.obtenerExpedientesResolucionDefinitiva(
                    Constantes.Tramite.DESISTIMIENTO));
            return this.agruparMotivos(expedientes);
        }
        boolean exclusion = Constantes.Tramite.EXCLUSION.equals(tramite);
        Integer estado = exclusion
                ? Constantes.EstadoExpediente.PROPUESTA_RESOLUCION_EXCLUSION_DEFINITIVO
                : Constantes.EstadoExpediente.PROPUESTA_RESOLUCION_DESISTIMIENTO_DEFINITIVO;
        Integer idEstado = this.utilConstantes.getGlobalCatalogosValores().get(estado);

        Integer idEstadoPendRevisionAleg = this.utilConstantes.getGlobalCatalogosValores()
                .get(Constantes.EstadoExpediente.PENDIENTE_REVISION_ALEGACIONES);
        Integer idEstadoProvisional = this.utilConstantes.getGlobalCatalogosValores()
                .get(exclusion ? Constantes.EstadoExpediente.EXCLUIDOS_PROVISIONAL
                        : Constantes.EstadoExpediente.DESISTIDO_PROVISIONAL);

        List<ResolucionExclusionDesistimientoDTO> expedientes;
        if (exclusion) {
            expedientes = this.expedienteDAO.listaResolucionExclusionDesistimiento(
                    this.idConvocatoria, Collections.singletonList(idEstado),
                    Constantes.Cata.REQUISITOS, idEstadoPendRevisionAleg, idEstadoProvisional);
        } else {
            expedientes = this.expedienteDAO.listaResolucionDesistimiento(
                    this.idConvocatoria, Collections.singletonList(idEstado),
                    idEstadoPendRevisionAleg, idEstadoProvisional);
        }
        return this.agruparMotivos(expedientes);
    }

    /**
     * Indica si se puede subir la resolución conjunta definitiva.
     *
     * @param esModoConsulta indica si la convocatoria está en modo consulta
     * @return true cuando el botón debe estar habilitado
     */
    public boolean habilitarBotonSubirResolucionConjunta(Boolean esModoConsulta) {
        return this.habilitarBotonSubirResolucionDefinitiva(
                Constantes.Tramite.RESOLUCION_EXCLUSION_DESISTIMIENTO_CONJUNTO, esModoConsulta);
    }

    /**
     * Indica si se puede descargar la resolución conjunta definitiva.
     *
     * @return true cuando el botón debe estar habilitado
     */
    public boolean habilitarBotonDescargarResolucionConjunta() {
        return Boolean.TRUE.equals(this.getResolucionExclusionDesistimientoConjunta())
                && this.getCodigoFicaResolucionExclusionDesistimiento() != null;
    }

    /**
     * Indica si se puede enviar la resolución conjunta a Portafirmas.
     *
     * @param esModoConsulta indica si la convocatoria está en modo consulta
     * @return true cuando el botón debe estar habilitado
     */
    public boolean habilitarBotonEnviarResolucionConjuntaPortafirmas(Boolean esModoConsulta) {
        return this.habilitarEnviarResolucionDefinitivaPortafirmas(
                Constantes.Tramite.RESOLUCION_EXCLUSION_DESISTIMIENTO_CONJUNTO, esModoConsulta);
    }


    /**
     * Sube a FICA el PDF sin firmar de la resolución conjunta de exclusión y
     * desistimiento y guarda su referencia documental.
     */
    public void cargarFicheroResolucionExclusionDesistimiento() {
        this.cargarFicheroResolucionDefinitiva(this.archivoResolucionDefinitiva,
                Constantes.Tramite.RESOLUCION_EXCLUSION_DESISTIMIENTO_CONJUNTO,
                "dialogSubirResolucionExclusionDesistimiento");
    }
    
    /** Descarga la resolución conjunta de exclusión y desistimiento. */
    public void descargarFicheroResolucionExclusionDesistimiento() {
        this.descargarFicheroResolucionDefinitiva(
                Constantes.Tramite.RESOLUCION_EXCLUSION_DESISTIMIENTO_CONJUNTO);
    }

    /** Envía a Portafirmas los dos listados con el mismo trámite conjunto. */
    public void enviarResolucionConjuntaPortafirmas() {
        this.enviarResolucionDefinitivaPortafirmas(
                Constantes.Tramite.RESOLUCION_EXCLUSION_DESISTIMIENTO_CONJUNTO);
    }
    
    /** Sube a FICA la resolución individual de exclusión. */
    public void cargarFicheroResolucionExclusion() {
        this.cargarFicheroResolucionDefinitiva(this.archivoResolucionExclusion,
                Constantes.Tramite.EXCLUSION, "dialogSubirResolucionExclusion");
    }

    /** Sube a FICA la resolución individual de desistimiento. */
    public void cargarFicheroResolucionDesistimiento() {
        this.cargarFicheroResolucionDefinitiva(this.archivoResolucionDesistimiento,
                Constantes.Tramite.DESISTIMIENTO, "dialogSubirResolucionDesistimiento");
    }

    /** Descarga de FICA la resolución individual de exclusión. */
    public void descargarFicheroResolucionExclusion() {
        this.descargarFicheroResolucionDefinitiva(Constantes.Tramite.EXCLUSION);
    }

    /** Descarga de FICA la resolución individual de desistimiento. */
    public void descargarFicheroResolucionDesistimiento() {
        this.descargarFicheroResolucionDefinitiva(Constantes.Tramite.DESISTIMIENTO);
    }
    
    /**
     * Estados incluidos en pantalla, Excel y descarga de la concesión.
     */
    private List<Integer> estadosVisiblesResolucionConcesion() {
        return Collections.singletonList(this.utilConstantes.getGlobalCatalogosValores()
                .get(Constantes.EstadoExpediente.CONCEDIDO_DEFINITIVO));
    }

    /**
     * VMM 01/12/26 MD-3320: listado "Orden de concesion - Concedidos" (pantalla y Excel). Expedientes en
     * estado 253 (Propuesta resolucion concedido definitivo) cuyo estado de concesion es 262 (pendiente
     * orden concesion concedido, pendientes de enviar) o 223 (concedido definitivo, ya enviados).
     * Es de solo consulta, por eso no depende del perfil.
     */
    private List<ResolucionConcesionDTO> listadoOrdenConcesionConcedidos() {
        return this.listadoOrdenConcesion(
                Constantes.EstadoExpediente.PROPUESTA_RESOLUCION_CONCEDIDO_DEFINITIVO, // 253
                Constantes.EstadoExpediente.PENDIENTE_PROPUESTA_RESOLUCION_CONCESION_CONCEDIDO_DEFINITIVO, // 262
                Constantes.EstadoExpediente.CONCEDIDO_DEFINITIVO); // 223
    }

    /**
     * VMM 01/12/26 MD-3320: listado "Orden de concesion - Denegados" (pantalla y Excel). Expedientes en
     * estado 254 (Propuesta resolucion denegado definitivo) cuyo estado de concesion es 263 (pendiente
     * orden concesion denegado) o 222 (denegado definitivo). Mismo criterio y perfiles que el de concedidos.
     */
    private List<ResolucionConcesionDTO> listadoOrdenConcesionDenegados() {
        return this.listadoOrdenConcesion(
                Constantes.EstadoExpediente.PROPUESTA_RESOLUCION_DENEGADO_DEFINITIVO, // 254
                Constantes.EstadoExpediente.PENDIENTE_PROPUESTA_RESOLUCION_CONCESION_DENEGADO_DEFINITIVO, // 263
                Constantes.EstadoExpediente.DENEGADO_DEFINITIVO); // 222
    }

    /**
     * VMM 01/12/26 MD-3320: expedientes de la convocatoria en el estado indicado cuyo estado de concesion
     * es alguno de los indicados (constantes NM, se traducen a ID con el catalogo).
     */
    private List<ResolucionConcesionDTO> listadoOrdenConcesion(Integer estadoExpediente,
            Integer... estadosConcesion) {
        Map<Integer, Integer> catalogo = this.utilConstantes.getGlobalCatalogosValores();
        Integer idEstado = catalogo.get(estadoExpediente);
        List<Integer> idsEstadoConcesion = new ArrayList<>();
        for (Integer constante : estadosConcesion) {
            Integer idValor = catalogo.get(constante);
            if (idValor != null) {
                idsEstadoConcesion.add(idValor);
            }
        }
        if (this.idConvocatoria == null || idEstado == null || idsEstadoConcesion.isEmpty()) {
            return new ArrayList<>();
        }
        return this.expedienteDAO.listaResolucionConcesion(this.idConvocatoria,
                Collections.singletonList(idEstado), idsEstadoConcesion);
    }

    /**
     * Asocia el PDF exclusivamente a los expedientes pendientes de concesión.
     */
    private void guardarFicheroResolucionConcesion(UploadedFile archivo) {
        Integer tramite = Constantes.Tramite.CONCESION_DEFINITIVA;
        String dialogo = "dialogSubirResolucionConcesion";
        try {
            if (!this.habilitarBotonSubirResolucionConcesion()) {
                throw new ServiceException(Constantes.Error.ERROR_VALORES_ENT);
            }
            if (archivo == null || archivo.getFileName() == null
                    || archivo.getFileName().isEmpty()) {
                this.mostrarMensajeElegirFichero = Boolean.TRUE;
                PrimefacesUtils.mostrarPopupPF(dialogo);
                return;
            }
            Integer tipoDocumento = this.obtenerTipoDocumentoResolucionDefinitiva(tramite);
            Integer idTramite = this.utilConstantes.getGlobalCatalogosValores().get(tramite);
            List<ResolucionConcesionDTO> expedientes =
                    this.obtenerExpedientesPendientesResolucionConcesion();
            int guardados = 0;
            byte[] contenido;
            try (InputStream entrada = archivo.getInputstream()) {
                contenido = IOUtils.toByteArray(entrada);
            }
            if (contenido.length == 0) {
                throw new ServiceException("El documento PDF no puede estar vacío.");
            }
            for (ResolucionConcesionDTO elemento : expedientes) {
                Integer idExpediente = elemento.getIdExpediente();
                if (this.documentoPtfrService.consultarDocumentoPortafirmaPorTramite(
                        idExpediente, idTramite)) {
                    continue;
                }
                ExpedienteDocDTO documento = this.getDocumentoResolucionConcesion(idExpediente);
                if (documento == null) {
                    documento = new ExpedienteDocDTO();
                }
                documento.setExpedienteDTO(this.expedienteService.buscarIdSimple(
                        idExpediente, Boolean.FALSE));
                documento.setTipoDocumentoDTO(this.catalogosValoresService.buscarId(tipoDocumento));
                documento.setTramiteDTO(this.catalogosValoresService.buscarId(idTramite));
                documento.setEstadoDTO(this.catalogosValoresService.buscarId(
                        this.utilConstantes.getGlobalCatalogosValores()
                                .get(Constantes.EstadoDocumento.REVISION_OK)));
                FicaMetadatos metadatos = new FicaMetadatos();
                metadatos.setNombreFichero(archivo.getFileName());
                metadatos.setFechaFichero(new Date());
                metadatos.setExtension(Constantes.Extensiones.PDF);
                metadatos.setUsuario(UserUtils.getUserName().toUpperCase());
                metadatos.setEncriptar(false);
                documento.setFicaMetadatos(metadatos);
                documento.setContenidoFichero(contenido);
                this.expedienteDocService.guardarResolucionConcesion(this.idConvocatoria, documento,
                        UserUtils.getUserName().toUpperCase());
                guardados++;
            }
            if (guardados == 0) {
                AtlasMessageUtils.addErrorMessageFromBundle(
                        ConstantesWeb.Mensajes.DOCUMENTO_MENSAJE_SUBIDA_KO);
                return;
            }
            AtlasMessageUtils.addInfoMessageFromBundle(
                    ConstantesWeb.Mensajes.DOCUMENTO_MENSAJE_SUBIDA_OK);
            this.mostrarMensajeElegirFichero = Boolean.FALSE;
            this.cerrarSubirResolucionConcesionDialog();
        }  catch (ServiceException | IOException e) {
            AtlasMessageUtils.addErrorMessageFromBundle(
                    ConstantesWeb.Mensajes.DOCUMENTO_MENSAJE_SUBIDA_KO);
            log.error(e.getMessage(), e);
        }
    }

    private void cargarFicheroResolucionDefinitiva(UploadedFile archivo, Integer tramite,
            String dialogo) {
        try {
            this.validarSubidaResolucionDefinitiva(tramite);
            if (archivo == null || archivo.getFileName() == null
                    || archivo.getFileName().isEmpty()) {
                this.mostrarMensajeElegirFichero = Boolean.TRUE;
                PrimefacesUtils.mostrarPopupPF(dialogo);
                return;
            }
            Integer tipoDocumento = this.obtenerTipoDocumentoResolucionDefinitiva(tramite);
            Integer idTramite = this.utilConstantes.getGlobalCatalogosValores().get(tramite);
            List<ResolucionExclusionDesistimientoDTO> expedientes =
                    this.obtenerExpedientesResolucionDefinitiva(tramite);
            int guardados = 0;
            byte[] contenido;
            try (InputStream entrada = archivo.getInputstream()) {
                contenido = IOUtils.toByteArray(entrada);
            }
            for (ResolucionExclusionDesistimientoDTO elemento : expedientes) {
                Integer idExpediente = elemento.getIdExpediente();
                if (this.documentoPtfrService.consultarDocumentoPortafirmaPorTramite(
                        idExpediente, idTramite)) {
                    continue;
                }
                ExpedienteDocDTO documento = this.getDocumentoResolucionDefinitiva(tramite,
                        idExpediente);
                if (documento == null) {
                    documento = new ExpedienteDocDTO();
                }
                documento.setExpedienteDTO(this.expedienteService.buscarIdSimple(
                        idExpediente, Boolean.FALSE));
                documento.setTipoDocumentoDTO(this.catalogosValoresService.buscarId(tipoDocumento));
                documento.setTramiteDTO(this.catalogosValoresService.buscarId(idTramite));
                documento.setEstadoDTO(this.catalogosValoresService.buscarId(
                        this.utilConstantes.getGlobalCatalogosValores()
                                .get(Constantes.EstadoDocumento.REVISION_OK)));
                FicaMetadatos metadatos = new FicaMetadatos();
                metadatos.setNombreFichero(archivo.getFileName());
                metadatos.setFechaFichero(new Date());
                metadatos.setExtension(Constantes.Extensiones.PDF);
                metadatos.setUsuario(UserUtils.getUserName().toUpperCase());
                metadatos.setEncriptar(false);
                documento.setFicaMetadatos(metadatos);
                documento.setContenidoFichero(contenido);
                boolean esSustitucion = documento.getCdFica() != null;
                documento = this.expedienteDocService.subirDocumentoFica(documento);
                if (esSustitucion) {
                    this.ficaService.actualizarMetadatos(documento.getCdFica(),
                            documento.getFicaMetadatos());
                }
                this.expedienteDocService.guardarConHistorico(documento,
                        UserUtils.getUserName().toUpperCase());
                guardados++;
            }
            if (guardados == 0) {
                AtlasMessageUtils.addErrorMessageFromBundle(
                        ConstantesWeb.Mensajes.DOCUMENTO_MENSAJE_SUBIDA_KO);
                return;
            }
            AtlasMessageUtils.addInfoMessageFromBundle(
                    ConstantesWeb.Mensajes.DOCUMENTO_MENSAJE_SUBIDA_OK);
            this.mostrarMensajeElegirFichero = Boolean.FALSE;
            if (Constantes.Tramite.EXCLUSION.equals(tramite)) {
                this.archivoResolucionExclusion = null;
            } else if (Constantes.Tramite.DESISTIMIENTO.equals(tramite)) {
                this.archivoResolucionDesistimiento = null;
            } else if (Constantes.Tramite.CONCESION_DEFINITIVA.equals(tramite)) {
                this.cerrarSubirResolucionConcesionDialog();
            } else {
                this.archivoResolucionDefinitiva = null;
            }
        }  catch (ServiceException | IOException e) {
            AtlasMessageUtils.addErrorMessageFromBundle(
                    ConstantesWeb.Mensajes.DOCUMENTO_MENSAJE_SUBIDA_KO);
            log.error(e.getMessage(), e);
        }
    }
    
    /**
     * Valida la subida para los expedientes pendientes, conservando los documentos ya enviados.
     */
    private void validarSubidaResolucionDefinitiva(Integer tramite) throws ServiceException {
        if (Constantes.Tramite.CONCESION_DEFINITIVA.equals(tramite)) {
            if (!this.habilitarBotonSubirResolucionConcesion()) {
                throw new ServiceException(Constantes.Error.ERROR_VALORES_ENT);
            }
            return;
        }
        // Refresca los envíos para proteger también las subidas desde una vista antigua.
        this.validarModoResolucionSeleccionado(tramite);
        // Reconsulta antes de ejecutar la acción.
        this.idConvocatoriaProvisionalesConsultados = null;
        boolean hayProvisionales = this.hayProvisionalesResolucion(tramite);
        if (hayProvisionales) {
            throw new ServiceException(
                    "No se puede subir la resolución hasta gestionar los expedientes provisionales o comprobar sus estados.");
        }
        if (!this.habilitarBotonSubirResolucionDefinitiva(tramite,
                this.convocatoriasBean.isModoConsulta())) {
            throw new ServiceException(
                    "No hay expedientes elegibles pendientes de envío para subir la resolución.");
        }
    }

    private void descargarFicheroResolucionDefinitiva(Integer tramite) {
        this.descargarDocumentoResolucion(this.getDocumentoResolucionDefinitiva(tramite));
    }

    /**
     * Descarga desde FICA el documento seleccionado por cada resolución.
     */
    private void descargarDocumentoResolucion(ExpedienteDocDTO documento) {
        try {
            if (documento != null && documento.getCdFica() != null) {
                FicaFichero fichero = this.ficaService.recuperar(documento.getCdFica());
                UtilesWeb.openFile(fichero.getDatosFichero(), fichero.getExtension(),
                        FilenameUtils.removeExtension(fichero.getNombreFichero()));
            } else {
                AtlasMessageUtils.addErrorMessageFromBundle(
                        ConstantesWeb.Mensajes.DOCUMENTO_MENSAJE_DESCARGAR_KO);
            }
        } catch (ServiceException e) {
            AtlasMessageUtils.addErrorMessageFromBundle(
                    ConstantesWeb.Mensajes.DOCUMENTO_MENSAJE_DESCARGAR_KO);
            log.error(e.getMessage(), e);
        }
    }

    /**
     * Obtiene el PDF más reciente de concesión de los concedidos definitivos aceptados.
     */
    private ExpedienteDocDTO getDocumentoResolucionConcesion() {
        try {
            List<AtlasFilter> filtros = this.filtrosDocumentoResolucionConcesion();
            filtros.add(new AtlasFilter("expediente.solicitud.convocatoria.idConvocatoria",
                    this.idConvocatoria, Operador.EQUALS));
            filtros.add(new AtlasFilter("expediente.estado.idValor",
                    this.estadosVisiblesResolucionConcesion(), Operador.IN));
            List<AtlasSort> orden = new ArrayList<>();
            orden.add(new AtlasSort(Constantes.Filtro.FILTRO_FECHA_ALTA, false));
            List<ExpedienteDocDTO> documentos = this.expedienteDocService.buscar(0, 1, filtros, orden);
            return documentos.isEmpty() ? null : documentos.get(0);
        } catch (ServiceException e) {
            log.error(e.getMessage(), e);
            return null;
        }
    }

    /**
     * Obtiene el documento de concesión de un expediente para su subida o envío.
     */
    private ExpedienteDocDTO getDocumentoResolucionConcesion(Integer idExpediente)
            throws ServiceException {
        List<AtlasFilter> filtros = this.filtrosDocumentoResolucionConcesion();
        filtros.add(new AtlasFilter(Constantes.Filtro.FILTRO_EXPEDIENTE_IDEXPEDIENTE,
                idExpediente, Operador.EQUALS));
        List<AtlasSort> orden = new ArrayList<>();
        orden.add(new AtlasSort(Constantes.Filtro.FILTRO_FECHA_ALTA, false));
        List<ExpedienteDocDTO> documentos = this.expedienteDocService.buscar(0, 1, filtros, orden);
        return documentos.isEmpty() ? null : documentos.get(0);
    }
    
    /**
     * Filtra documentos de concesión activos de expedientes, solicitudes y convocatorias vigentes.
     */
    private List<AtlasFilter> filtrosDocumentoResolucionConcesion() {
        List<AtlasFilter> filtros = new ArrayList<>();
        filtros.add(new AtlasFilter(Constantes.Filtro.FILTRO_FCBAJA, Operador.NULL));
        filtros.add(new AtlasFilter(Constantes.Filtro.FILTRO_COMPONENTE_TIPO_DOCUMENTO,
                this.utilConstantes.getGlobalCatalogosValores()
                        .get(Constantes.TipoDocumento.PROPUESTA_RESOLUCION_DEFINITIVA), Operador.EQUALS));
        filtros.add(new AtlasFilter(Constantes.Filtro.FILTRO_TRAMITE,
                this.utilConstantes.getGlobalCatalogosValores()
                        .get(Constantes.Tramite.CONCESION_DEFINITIVA), Operador.EQUALS));
        filtros.add(new AtlasFilter("expediente.fcBajaFila", Operador.NULL));
        filtros.add(new AtlasFilter("expediente.solicitud.fcBajaFila", Operador.NULL));
        filtros.add(new AtlasFilter("expediente.solicitud.convocatoria.fcBajaFila", Operador.NULL));
        return filtros;
    }
    
    private boolean existeResolucionDefinitiva(Integer tramite) {
        ExpedienteDocDTO documento = this.getDocumentoResolucionDefinitiva(tramite);
        return documento != null && documento.getCdFica() != null;
    }

    private ExpedienteDocDTO getDocumentoResolucionDefinitiva(Integer tramite) {
        try {
            Integer estadoPropuesta;
            Integer estadoFinal;

            if (Constantes.Tramite.EXCLUSION.equals(tramite)) {
                estadoPropuesta = Constantes.EstadoExpediente.PROPUESTA_RESOLUCION_EXCLUSION_DEFINITIVO;
                estadoFinal = Constantes.EstadoExpediente.EXCLUIDO;
            } else {
                estadoPropuesta = Constantes.EstadoExpediente.PROPUESTA_RESOLUCION_DESISTIMIENTO_DEFINITIVO;
                estadoFinal = Constantes.EstadoExpediente.DESISTIDO;
            }
            List<AtlasFilter> filtros = this.filtrosDocumentoResolucionDefinitiva(tramite);
            filtros.add(new AtlasFilter("expediente.solicitud.convocatoria.idConvocatoria",
                    this.idConvocatoria, Operador.EQUALS));
            filtros.add(new AtlasFilter("expediente.fcBajaFila", Operador.NULL));
            List<Integer> estados = new ArrayList<>(Arrays.asList(
                    this.utilConstantes.getGlobalCatalogosValores().get(estadoPropuesta),
                    this.utilConstantes.getGlobalCatalogosValores().get(estadoFinal)));
            if (Constantes.Tramite.RESOLUCION_EXCLUSION_DESISTIMIENTO_CONJUNTO.equals(tramite)) {
                estados.add(this.utilConstantes.getGlobalCatalogosValores().get(
                        Constantes.EstadoExpediente.PROPUESTA_RESOLUCION_EXCLUSION_DEFINITIVO));
                estados.add(this.utilConstantes.getGlobalCatalogosValores().get(
                        Constantes.EstadoExpediente.EXCLUIDO));
            }
            filtros.add(new AtlasFilter("expediente.estado.idValor", estados, Operador.IN));
            List<AtlasSort> orden = new ArrayList<>();
            orden.add(new AtlasSort(Constantes.Filtro.FILTRO_FECHA_ALTA, false));
            List<ExpedienteDocDTO> documentos = this.expedienteDocService.buscar(0, 1, filtros, orden);
            return documentos.isEmpty() ? null : documentos.get(0);
        } catch (ServiceException e) {
            log.error(e.getMessage(), e);
            return null;
        }
    }

    private ExpedienteDocDTO getDocumentoResolucionDefinitiva(Integer tramite,
            Integer idExpediente) throws ServiceException {
        List<AtlasFilter> filtros = this.filtrosDocumentoResolucionDefinitiva(tramite);
        filtros.add(new AtlasFilter(Constantes.Filtro.FILTRO_EXPEDIENTE_IDEXPEDIENTE,
                idExpediente, Operador.EQUALS));
        List<AtlasSort> orden = new ArrayList<>();
        orden.add(new AtlasSort(Constantes.Filtro.FILTRO_FECHA_ALTA, false));
        List<ExpedienteDocDTO> documentos = this.expedienteDocService.buscar(0, 1, filtros, orden);
        return documentos.isEmpty() ? null : documentos.get(0);
    }

    private List<AtlasFilter> filtrosDocumentoResolucionDefinitiva(Integer tramite) {
        Integer tipoDocumento = this.obtenerTipoDocumentoResolucionDefinitiva(tramite);
        Integer idTramite = this.utilConstantes.getGlobalCatalogosValores().get(tramite);
        List<AtlasFilter> filtros = new ArrayList<>();
        filtros.add(new AtlasFilter(Constantes.Filtro.FILTRO_FCBAJA, Operador.NULL));
        filtros.add(new AtlasFilter(Constantes.Filtro.FILTRO_COMPONENTE_TIPO_DOCUMENTO,
                tipoDocumento, Operador.EQUALS));
        filtros.add(new AtlasFilter(Constantes.Filtro.FILTRO_TRAMITE, idTramite, Operador.EQUALS));
        return filtros;
    }
    
    /** Obtiene el tipo documental según se trate de resolución individual o conjunta. */
    private Integer obtenerTipoDocumentoResolucionDefinitiva(Integer tramite) {
        return this.utilConstantes.getGlobalCatalogosValores()
                .get(Constantes.TipoDocumento.PROPUESTA_RESOLUCION_DEFINITIVA);
    }

    /**
     * Obtiene el código FICA de la resolución conjunta de exclusión y desistimiento.
     *
     * @return código FICA del documento o {@code null} si todavía no se ha subido
     */
    public Integer getCodigoFicaResolucionExclusionDesistimiento() {
        ExpedienteDocDTO documento = this.getDocumentoResolucionDefinitiva(
                Constantes.Tramite.RESOLUCION_EXCLUSION_DESISTIMIENTO_CONJUNTO);
        return documento != null ? documento.getCdFica() : null;
    }
    
    /**
     * Descarga en un único Excel los expedientes excluidos y desistidos de la
     * convocatoria.
     */
    public void descargarExcelResolucionExclusionDesistimiento() {
        try (ByteArrayOutputStream salida = new ByteArrayOutputStream();
                HSSFWorkbook libro = new HSSFWorkbook()) {

            // Recupera todos los estados visibles
            AtlasListAndCount<ResolucionExclusionDesistimientoDTO> resultadoExcluidos =
                    this.obtenerExcluidosDefinitivos(0, -1, null, null);
            AtlasListAndCount<ResolucionExclusionDesistimientoDTO> resultadoDesistidos =
                    this.obtenerDesistidosDefinitivos(0, -1, null, null);
            List<ResolucionExclusionDesistimientoDTO> excluidos = resultadoExcluidos.getResultados();
            List<ResolucionExclusionDesistimientoDTO> desistidos = resultadoDesistidos.getResultados();

            this.crearHojaResolucion(libro, "Expedientes excluidos", excluidos);
            this.crearHojaResolucion(libro, "Expedientes desistidos", desistidos);
            libro.write(salida);
            UtilesWeb.openFile(salida.toByteArray(), Constantes.Extensiones.XLS,
                    "Resolucion_exclusion_desistimiento");
        } catch (IOException e) {
            AtlasMessageUtils.addErrorMessageFromBundle(
                    ConstantesWeb.Mensajes.DOCUMENTO_MENSAJE_DESCARGAR_KO);
            log.error(e.getMessage(), e);
        }
    }
    
    /**
     * Descarga los expedientes concedidos definitivos aceptados de la convocatoria.
     */
    public void descargarExcelResolucionConcesion() {
        if (this.idConvocatoria == null) {
            AtlasMessageUtils.addErrorMessageFromBundle(
                    ConstantesWeb.Mensajes.DOCUMENTO_MENSAJE_DESCARGAR_KO);
            return;
        }

        try (ByteArrayOutputStream salida = new ByteArrayOutputStream();
                HSSFWorkbook libro = new HSSFWorkbook()) {
            // VMM 01/12/26 MD-3320: una hoja por listado de pantalla (concedidos y denegados)
            this.crearHojaResolucionConcesion(libro, "Concedidos", this.listadoOrdenConcesionConcedidos());
            this.crearHojaResolucionConcesion(libro, "Denegados", this.listadoOrdenConcesionDenegados());
            libro.write(salida);
            UtilesWeb.openFile(salida.toByteArray(), Constantes.Extensiones.XLS,
                    "Resolucion_concesion");
        } catch (IOException e) {
            AtlasMessageUtils.addErrorMessageFromBundle(
                    ConstantesWeb.Mensajes.DOCUMENTO_MENSAJE_DESCARGAR_KO);
            log.error(e.getMessage(), e);
        }
    }

    /**
     * Crea la hoja de expedientes concedidos con las columnas del listado.
     *
     * @param libro libro Excel
     * @param expedientes expedientes que se incluirán
     */
    private void crearHojaResolucionConcesion(HSSFWorkbook libro, String nombreHoja,
            List<ResolucionConcesionDTO> expedientes) {
        HSSFSheet hoja = libro.createSheet(nombreHoja); // VMM 01/12/26 MD-3320: hoja por listado
        String[] cabeceras = { "Línea", "Nombre o razón social de la empresa",
                "Número de expediente", "Estado del expediente", "NIF",
                "Estado de concesión" }; // VMM 01/12/26 MD-3320
        HSSFRow cabecera = hoja.createRow(0);
        for (int columna = 0; columna < cabeceras.length; columna++) {
            cabecera.createCell(columna).setCellValue(cabeceras[columna]);
        }

        int numeroFila = 1;
        for (ResolucionConcesionDTO expediente : expedientes) {
            HSSFRow fila = hoja.createRow(numeroFila++);
            fila.createCell(0).setCellValue(this.valorExcel(expediente.getLinea()));
            fila.createCell(1).setCellValue(this.valorExcel(expediente.getNombreEmpresa()));
            fila.createCell(2).setCellValue(this.valorExcel(expediente.getNumeroExpediente()));
            fila.createCell(3).setCellValue(this.valorExcel(expediente.getEstadoExpediente()));
            fila.createCell(4).setCellValue(this.valorExcel(expediente.getNif()));
            fila.createCell(5).setCellValue(this.valorExcel(expediente.getEstadoConcesion())); // VMM 01/12/26 MD-3320
        }

        for (int columna = 0; columna < cabeceras.length; columna++) {
            hoja.autoSizeColumn(columna);
        }
    }

    /**
     * Crea una hoja del Excel con las columnas mostradas en pantalla.
     *
     * @param libro libro Excel
     * @param nombreHoja nombre de la hoja
     * @param expedientes expedientes que se incluirán
     */
    private void crearHojaResolucion(HSSFWorkbook libro, String nombreHoja,
            List<ResolucionExclusionDesistimientoDTO> expedientes) {
        HSSFSheet hoja = libro.createSheet(nombreHoja);
        String[] cabeceras = { "Línea", "Nombre empresa", "Expediente", "Estado expediente",
                "NIF", "Código motivo" };
        HSSFRow cabecera = hoja.createRow(0);
        for (int columna = 0; columna < cabeceras.length; columna++) {
            cabecera.createCell(columna).setCellValue(cabeceras[columna]);
        }

        int numeroFila = 1;
        for (ResolucionExclusionDesistimientoDTO expediente : expedientes) {
            HSSFRow fila = hoja.createRow(numeroFila++);
            fila.createCell(0).setCellValue(this.valorExcel(expediente.getLinea()));
            fila.createCell(1).setCellValue(this.valorExcel(expediente.getNombreEmpresa()));
            fila.createCell(2).setCellValue(this.valorExcel(expediente.getNumeroExpediente()));
            fila.createCell(3).setCellValue(this.valorExcel(expediente.getEstadoExpediente()));
            fila.createCell(4).setCellValue(this.valorExcel(expediente.getNif()));
            fila.createCell(5).setCellValue(this.valorExcel(expediente.getCodigoMotivo()));
        }

        for (int columna = 0; columna < cabeceras.length; columna++) {
            hoja.autoSizeColumn(columna);
        }
    }

    /**
     * Devuelve un valor apto para una celda de texto.
     *
     * @param valor valor original
     * @return valor original o cadena vacía si es nulo
     */
    private String valorExcel(String valor) {
        return valor == null ? "" : valor;
    }

    // VMM 27/10/26 MD-3094: pestaña "Comisión de selección" de la resolución de convocatoria.
    /** Resultado que se muestra mientras la Comisión no haya fijado un estado provisional. */
    private static final String COMISION_PENDIENTE_PROPUESTA = "Pendiente de propuesta";

    /**
     * Obtiene el listado de expedientes de la convocatoria para la Comisión de selección, con el
     * orden de prelación y el crédito acumulado ya calculados.
     *
     * @return expedientes en estado de propuesta o pendientes de la convocatoria
     */
    private List<ComisionSeleccionDTO> obtenerListadoComisionSeleccion() {
        if (this.idConvocatoria == null) {
            return new ArrayList<>();
        }

        // Estados del expediente que NO entran en el listado: los que ya se muestran en la subpestaña
        // de Resolución Exclusión/Desistimiento (excluidos: 251, 249, 214; desistidos: 252, 248, 213)
        List<Integer> idsEstadoExcluidos = new ArrayList<>();
        for (Integer estado : Arrays.asList(
                Constantes.EstadoExpediente.PROPUESTA_RESOLUCION_EXCLUSION_DEFINITIVO,
                Constantes.EstadoExpediente.EXCLUIDOS_PROVISIONAL,
                Constantes.EstadoExpediente.EXCLUIDO,
                Constantes.EstadoExpediente.PROPUESTA_RESOLUCION_DESISTIMIENTO_DEFINITIVO,
                Constantes.EstadoExpediente.DESISTIDO_PROVISIONAL,
                Constantes.EstadoExpediente.DESISTIDO)) {
            idsEstadoExcluidos.add(this.utilConstantes.getGlobalCatalogosValores().get(estado));
        }

        // Estados provisionales que ya implican un resultado de la Comisión
        List<Integer> idsResultadoComision = new ArrayList<>();
        for (Integer estado : Arrays.asList(Constantes.EstadoExpediente.APROBADO_PROVISIONAL,
                Constantes.EstadoExpediente.PROPUESTA_RESOLUCION_RESERVA_PROVISIONAL,
                Constantes.EstadoExpediente.DENEGADO_PROVISIONAL)) {
            idsResultadoComision.add(this.utilConstantes.getGlobalCatalogosValores().get(estado));
        }

        List<ComisionSeleccionDTO> listado = this.expedienteDAO
                .listaComisionSeleccion(this.idConvocatoria, idsEstadoExcluidos);

        // El DAO ya los devuelve por puntuacion descendente (desempate por idExpediente)
        int orden = 1;
        BigDecimal acumulado = BigDecimal.ZERO;
        for (ComisionSeleccionDTO expediente : listado) {
            expediente.setOrden(orden++);
            if (expediente.getCuantiaPropuesta() != null) {
                acumulado = acumulado.add(BigDecimal.valueOf(expediente.getCuantiaPropuesta()));
            }
            expediente.setCreditoAcumulado(acumulado.doubleValue());
            if (expediente.getIdEstadoComite() != null) {
                // VMM 18/11/26 MD-3226: resultado y motivo ya grabados por la Comisión
                expediente.setResultadoComision(expediente.getDsEstadoComite());
            } else {
                expediente.setResultadoComision(
                        idsResultadoComision.contains(expediente.getIdEstadoProvisional())
                                ? expediente.getDsEstadoProvisional()
                                : COMISION_PENDIENTE_PROPUESTA);
            }
            expediente.setMotivo(this.valorExcel(expediente.getMotivo()));
        }
        return listado;
    }

    /**
     * Listado paginado de la pestaña "Comisión de selección".
     *
     * @param index primer elemento de la página
     * @param pageSize número de elementos de la página
     * @param orderBean orden del listado
     * @param filtros filtros del listado
     * @return listado paginado de expedientes
     */
    public AtlasListAndCount<ComisionSeleccionDTO> obtenerComisionSeleccion(final int index,
            final int pageSize, Object orderBean, Object filtros) {
        List<ComisionSeleccionDTO> listado = this.obtenerListadoComisionSeleccion();

        AtlasListAndCount<ComisionSeleccionDTO> resultado = new AtlasListAndCount<>();
        resultado.setTotal(listado.size());
        if (pageSize < 0) {
            resultado.setResultados(listado);
        } else if (index < listado.size()) {
            resultado.setResultados(new ArrayList<>(
                    listado.subList(index, Math.min(index + pageSize, listado.size()))));
        } else {
            resultado.setResultados(new ArrayList<>());
        }
        return resultado;
    }

    /**
     * Cabeceras de un bloque de desglose del Excel: primero el importe de cada partida por
     * anualidad (ANU1: partida 1, 2, 3...; ANU2: ...), después el total de cada anualidad y, por
     * último, el total.
     *
     * @param prefijo prefijo de las cabeceras (SOL o CONC)
     * @param cabeceraTotal cabecera de la última columna (total del bloque)
     * @param importes desglose de importes, con las partidas y anualidades presentes
     * @return cabeceras del bloque
     */
    private List<String> cabecerasDesgloseComision(String prefijo, String cabeceraTotal,
            ComisionImportesDTO importes) {
        List<String> cabeceras = new ArrayList<>();
        for (Integer anualidad : importes.getAnualidades()) {
            for (String partida : importes.getPartidas().values()) {
                cabeceras.add(prefijo + " " + partida + " ANU" + anualidad);
            }
        }
        for (Integer anualidad : importes.getAnualidades()) {
            cabeceras.add(prefijo + " TOTAL ANU" + anualidad);
        }
        cabeceras.add(cabeceraTotal);
        return cabeceras;
    }

    /**
     * Escribe en la fila un bloque de desglose (mismo orden que las cabeceras de
     * {@link #cabecerasDesgloseComision}) y devuelve la siguiente columna libre. Las celdas sin
     * importe se dejan vacías.
     *
     * @param fila fila del expediente
     * @param columnaInicio primera columna del bloque
     * @param estiloImporte estilo numérico de los importes
     * @param importes desglose de importes (partidas y anualidades)
     * @param importesExpediente importes del expediente: partida -> anualidad -> importe
     * @return columna siguiente al bloque
     */
    private int escribirDesgloseComision(HSSFRow fila, int columnaInicio,
            HSSFCellStyle estiloImporte, ComisionImportesDTO importes,
            Map<Integer, Map<Integer, Double>> importesExpediente) {
        int columna = columnaInicio;
        Map<Integer, Double> totalPorAnualidad = new LinkedHashMap<>();
        Double total = null;

        for (Integer anualidad : importes.getAnualidades()) {
            for (Integer idPartida : importes.getPartidas().keySet()) {
                Double importe = importesExpediente == null ? null
                        : importesExpediente.getOrDefault(idPartida, Collections.emptyMap())
                                .get(anualidad);
                if (importe != null) {
                    this.escribirImporte(fila, columna, importe, estiloImporte);
                    totalPorAnualidad.merge(anualidad, importe, Double::sum);
                    total = total == null ? importe : total + importe;
                }
                columna++;
            }
        }
        for (Integer anualidad : importes.getAnualidades()) {
            Double importe = totalPorAnualidad.get(anualidad);
            if (importe != null) {
                this.escribirImporte(fila, columna, importe, estiloImporte);
            }
            columna++;
        }
        if (total != null) {
            this.escribirImporte(fila, columna, total, estiloImporte);
        }
        return columna + 1;
    }

    private void escribirImporte(HSSFRow fila, int columna, Double importe,
            HSSFCellStyle estiloImporte) {
        HSSFCell celda = fila.createCell(columna);
        celda.setCellValue(importe);
        celda.setCellStyle(estiloImporte);
    }

    private HSSFFont fuenteNegrita(HSSFWorkbook libro) {
        HSSFFont fuente = libro.createFont();
        fuente.setBold(true);
        return fuente;
    }

    private HSSFCellStyle estiloCabeceraColor(HSSFWorkbook libro, IndexedColors color) {
        HSSFCellStyle estilo = libro.createCellStyle();
        estilo.setFont(this.fuenteNegrita(libro));
        estilo.setFillForegroundColor(color.getIndex());
        estilo.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        return estilo;
    }

    /**
     * VMM 28/10/26 MD-3094: textos de los resultados que puede elegir la Comisión (estados provisionales
     * Concedido 219, Reserva 255 y Desestimado 218), tal como están en el catálogo, para el desplegable
     * de la columna Resultado Comisión del Excel.
     *
     * @return descripciones de los tres estados (vacío si no se pueden obtener o no caben en la lista)
     */
    private String[] obtenerOpcionesResultadoComision() {
        List<String> opciones = new ArrayList<>(this.obtenerResultadosComision().keySet());
        if (opciones.isEmpty()) {
            return new String[0];
        }

        // una lista explícita de un .xls no puede pasar de 255 caracteres en total (con separadores)
        int total = 0;
        for (String opcion : opciones) {
            total += opcion.length() + 1;
        }
        if (total > 255) {
            log.warn("Las opciones de Resultado Comisión no caben en la lista desplegable del Excel ({} caracteres)",
                    total);
            return new String[0];
        }
        return opciones.toArray(new String[0]);
    }

    /**
     * VMM 18/11/26 MD-3226: resultados que puede dar la Comisión, del catálogo: Pendiente Propuesta
     * resolución Concedido provisional (256) y Desestimado provisional (257).
     * VMM 24/11/26 MD-3291: también Reserva (258) y Suspenso (1990); estos dos solo se graban como
     * resultado de la Comisión, no cambian el estado del expediente al enviar a Portafirmas.
     *
     * @return texto del catálogo -> idValor, en ese orden (vacío si no se pueden obtener)
     */
    private Map<String, Integer> obtenerResultadosComision() {
        Map<String, Integer> resultados = new LinkedHashMap<>();
        try {
            for (Integer estado : Arrays.asList(
                    Constantes.EstadoExpediente.PENDIENTE_PROPUESTA_RESOLUCION_CONCEDIDO_PROVISIONAL,
                    Constantes.EstadoExpediente.PENDIENTE_PROPUESTA_RESOLUCION_DESESTIMADO_PROVISIONAL,
                    Constantes.EstadoExpediente.PENDIENTE_PROPUESTA_RESOLUCION_RESERVA_PROVISIONAL,
                    Constantes.EstadoExpediente.PENDIENTE_PROPUESTA_RESOLUCION_SUSPENSO_PROVISIONAL)) {
                Integer idValor = this.utilConstantes.getGlobalCatalogosValores().get(estado);
                if (idValor == null) {
                    // VMM 24/11/26 MD-3291: valor aun no dado de alta en el catalogo de este entorno
                    log.warn("MD-3291 resultado de la Comisión sin valor en catálogo: constante {}", estado);
                    continue;
                }
                CatalogosValoresDTO valor = this.catalogosValoresService.buscarId(idValor);
                if (valor != null && valor.getDsValor() != null && !valor.getDsValor().isEmpty()) {
                    resultados.put(valor.getDsValor(), idValor);
                }
            }
        } catch (ServiceException e) {
            log.error(e.getMessage(), e);
            return new LinkedHashMap<>();
        }
        return resultados;
    }

    /**
     * VMM 17/11/26 MD-3226: el resultado de la Comisión solo lo puede subir el perfil gestor (no en
     * modo consulta).
     *
     * @return true si se muestra habilitado el botón «Subir resultado de la Comisión»
     */
    public boolean habilitarSubirResultadoComision() {
        // VMM 18/11/26 MD-3226: el bean es de request; si se ha perdido el id se recupera de la convocatoria
        if (this.idConvocatoria == null && this.convocatoriasBean != null
                && this.convocatoriasBean.getConvocatoriaDTO() != null) {
            this.idConvocatoria = this.convocatoriasBean.getConvocatoriaDTO().getIdConvocatoria();
        }
        // VMM 18/11/26 MD-3226: perfil gestor, y tambien administradores (no gestor externo ni auditor)
        // VMM 30/11/26 MD-3323: se anade el supervisor (ROLE_3), que en el resto de TRAM actua como gestor
        boolean perfilPermitido = Boolean.TRUE.equals(this.infoUsuarioBean.getRolGestor())
                || Boolean.TRUE.equals(this.infoUsuarioBean.getRolSupervisor())
                || Boolean.TRUE.equals(this.infoUsuarioBean.getRolAdministrador())
                || Boolean.TRUE.equals(this.infoUsuarioBean.getRolSuperAdministrador());
        return this.idConvocatoria != null
                && !Boolean.TRUE.equals(this.convocatoriasBean.isModoConsulta())
                && perfilPermitido
                // VMM 30/11/26 MD-3321: no se puede subir si ya se envio la resolucion provisional
                && !this.isResolucionProvisionalEnviada();
    }

    /**
     * VMM 30/11/26 MD-3321: indica si la convocatoria ya tiene enviada la resolucion provisional
     * (envio padre, ID_DOC_PTFR_PADRE = 0, del tramite 420). Se consulta una vez por peticion y convocatoria
     * (el bean es de request y el metodo se evalua varias veces al pintar). Si falla la consulta se
     * considera enviada para no dejar subir el Excel.
     */
    public boolean isResolucionProvisionalEnviada() {
        if (this.idConvocatoria == null) {
            return false;
        }
        if (!this.idConvocatoria.equals(this.idConvocatoriaResolProvConsultada)) {
            this.idConvocatoriaResolProvConsultada = this.idConvocatoria;
            try {
                this.resolucionProvisionalEnviada = this.documentoPtfrService
                        .existeResolucionProvisionalEnviada(this.idConvocatoria);
            } catch (ServiceException e) {
                log.error("MD-3321 error consultando la resolucion provisional enviada de la convocatoria "
                        + this.idConvocatoria, e);
                this.resolucionProvisionalEnviada = Boolean.TRUE;
            }
        }
        return Boolean.TRUE.equals(this.resolucionProvisionalEnviada);
    }

    /** VMM 30/11/26 MD-3321: mensaje de por que no se puede subir el resultado de la Comision */
    private void mostrarMotivoNoSubirResultadoComision() {
        if (this.isResolucionProvisionalEnviada()) {
            AtlasMessageUtils.addErrorMessageFromBundle("resolucion.comision.seleccion.subir.resolucion.provisional");
        } else {
            AtlasMessageUtils.addErrorMessageFromBundle("resolucion.comision.seleccion.subir.perfil");
        }
    }

    /** VMM 17/11/26 MD-3226: abre el diálogo de carga del Excel de la Comisión. */
    public void subirResultadoComisionDialog() {
        this.archivoResultadoComision = null;
        if (!this.habilitarSubirResultadoComision()) {
            this.mostrarMotivoNoSubirResultadoComision();
            return;
        }
        PrimefacesUtils.mostrarPopupPF("dialogSubirResultadoComision");
    }

    /** VMM 17/11/26 MD-3226: cierra el diálogo de carga del Excel de la Comisión. */
    public void cerrarSubirResultadoComisionDialog() {
        this.archivoResultadoComision = null;
        PrimefacesUtils.ocultarPopupPF("dialogSubirResultadoComision");
    }

    /**
     * VMM 17/11/26 MD-3226: carga el Excel de la Comisión cumplimentado por los gestores. Se comprueba
     * el perfil, que sea un .xls no vacío y que se pueda abrir. Las validaciones del contenido y la
     * previsualización van a continuación.
     */
    public void cargarResultadoComision() {
        // se vuelve a comprobar aquí: el botón se oculta en la vista, pero la acción no debe
        // poder lanzarse sin el perfil gestor
        if (!this.habilitarSubirResultadoComision()) {
            this.mostrarMotivoNoSubirResultadoComision();
            return;
        }
        UploadedFile archivo = this.archivoResultadoComision;
        if (archivo == null || archivo.getFileName() == null || archivo.getSize() == 0
                || !Constantes.Extensiones.XLS.equalsIgnoreCase(
                        FilenameUtils.getExtension(archivo.getFileName()))) {
            AtlasMessageUtils.addErrorMessageFromBundle("resolucion.comision.seleccion.subir.xls");
            PrimefacesUtils.mostrarPopupPF("dialogSubirResultadoComision");
            return;
        }

        List<String> errores;
        ArrayList<ComisionSeleccionDTO> filasValidas = new ArrayList<>();
        try (InputStream entrada = archivo.getInputstream();
                HSSFWorkbook libro = new HSSFWorkbook(entrada)) {
            errores = this.validarExcelResultadoComision(libro, filasValidas);
            log.info("MD-3226 Excel Comisión convocatoria {}: fichero {}, {} errores",
                    this.idConvocatoria, archivo.getFileName(), errores.size());
        } catch (IOException | RuntimeException e) {
            log.error(e.getMessage(), e);
            AtlasMessageUtils.addErrorMessageFromBundle(
                    "resolucion.comision.seleccion.subir.ilegible");
            PrimefacesUtils.mostrarPopupPF("dialogSubirResultadoComision");
            return;
        }

        if (!errores.isEmpty()) {
            // no se actualiza nada: se muestran todos los incumplimientos en una ventana modal
            this.erroresResultadoComision = errores;
            PrimefacesUtils.mostrarPopupPF("dialogErroresResultadoComision");
            return;
        }
        // VMM 18/11/26 MD-3226: todo correcto -> previsualización. Los resultados se guardan en sesión
        // (el bean es de request) hasta que el gestor confirme o cancele; aún no se graba nada.
        this.sesionResultadoComision().put(this.claveSesionResultadoComision(), filasValidas);
        PrimefacesUtils.ocultarPopupPF("dialogSubirResultadoComision");
        PrimefacesUtils.mostrarPopupPF("dialogPrevisualizarResultadoComision");
    }

    /** VMM 18/11/26 MD-3226: clave de sesión de los resultados pendientes de confirmar. */
    private String claveSesionResultadoComision() {
        return "MD3226_resultadoComision_" + this.idConvocatoria;
    }

    private Map<String, Object> sesionResultadoComision() {
        return FacesContext.getCurrentInstance().getExternalContext().getSessionMap();
    }

    /** VMM 18/11/26 MD-3226: resultados validados pendientes de confirmar (null si no hay). */
    @SuppressWarnings("unchecked")
    private List<ComisionSeleccionDTO> obtenerResultadosPendientesComision() {
        if (this.idConvocatoria == null) {
            return null;
        }
        return (List<ComisionSeleccionDTO>) this.sesionResultadoComision()
                .get(this.claveSesionResultadoComision());
    }

    /**
     * VMM 18/11/26 MD-3226: resumen de la previsualización: nº de expedientes y cuantía de subvención
     * propuesta (Ayuda concedida) por resultado. Denegado no suma cuantía, así que la cuantía total
     * es la de los concedidos.
     *
     * @return filas Concedido, Denegado y Total
     */
    public List<ResumenResultadoComision> getResumenResultadoComision() {
        List<ComisionSeleccionDTO> pendientes = this.obtenerResultadosPendientesComision();
        Integer idConcedido = this.utilConstantes.getGlobalCatalogosValores()
                .get(Constantes.EstadoExpediente.PENDIENTE_PROPUESTA_RESOLUCION_CONCEDIDO_PROVISIONAL);
        Integer idDenegado = this.utilConstantes.getGlobalCatalogosValores()
                .get(Constantes.EstadoExpediente.PENDIENTE_PROPUESTA_RESOLUCION_DESESTIMADO_PROVISIONAL);
        // VMM 24/11/26 MD-3291: Reserva y Suspenso, sin cuantía (como Denegado)
        Integer idReserva = this.utilConstantes.getGlobalCatalogosValores()
                .get(Constantes.EstadoExpediente.PENDIENTE_PROPUESTA_RESOLUCION_RESERVA_PROVISIONAL);
        Integer idSuspenso = this.utilConstantes.getGlobalCatalogosValores()
                .get(Constantes.EstadoExpediente.PENDIENTE_PROPUESTA_RESOLUCION_SUSPENSO_PROVISIONAL);

        int numConcedido = 0;
        int numDenegado = 0;
        int numReserva = 0;
        int numSuspenso = 0;
        BigDecimal importeConcedido = BigDecimal.ZERO;
        if (pendientes != null) {
            for (ComisionSeleccionDTO fila : pendientes) {
                if (Objects.equals(fila.getIdEstadoComite(), idConcedido)) {
                    numConcedido++;
                    if (fila.getCuantiaPropuesta() != null) {
                        importeConcedido = importeConcedido
                                .add(BigDecimal.valueOf(fila.getCuantiaPropuesta()));
                    }
                } else if (Objects.equals(fila.getIdEstadoComite(), idDenegado)) {
                    numDenegado++;
                } else if (idReserva != null && Objects.equals(fila.getIdEstadoComite(), idReserva)) {
                    numReserva++;
                } else if (idSuspenso != null && Objects.equals(fila.getIdEstadoComite(), idSuspenso)) {
                    numSuspenso++;
                }
            }
        }
        List<ResumenResultadoComision> resumen = new ArrayList<>();
        resumen.add(new ResumenResultadoComision("Concedido", numConcedido, importeConcedido));
        resumen.add(new ResumenResultadoComision("Denegado", numDenegado, null));
        resumen.add(new ResumenResultadoComision("Reserva", numReserva, null));
        resumen.add(new ResumenResultadoComision("Suspenso", numSuspenso, null));
        resumen.add(new ResumenResultadoComision("Total",
                numConcedido + numDenegado + numReserva + numSuspenso, importeConcedido));
        return resumen;
    }

    /** VMM 18/11/26 MD-3226: fila del resumen de la previsualización del resultado de la Comisión. */
    @Getter
    public static class ResumenResultadoComision implements java.io.Serializable {
        private static final long serialVersionUID = 1L;
        private final String resultado;
        private final int numeroExpedientes;
        /** null: no aplica (Denegado) */
        private final BigDecimal cuantia;

        public ResumenResultadoComision(String resultado, int numeroExpedientes, BigDecimal cuantia) {
            this.resultado = resultado;
            this.numeroExpedientes = numeroExpedientes;
            this.cuantia = cuantia;
        }
    }

    /** VMM 18/11/26 MD-3226: «Cancelar» de la previsualización: no se incorpora ningún resultado. */
    public void cancelarResultadoComision() {
        if (this.idConvocatoria != null) {
            this.sesionResultadoComision().remove(this.claveSesionResultadoComision());
        }
        PrimefacesUtils.ocultarPopupPF("dialogPrevisualizarResultadoComision");
    }

    /**
     * VMM 18/11/26 MD-3226: «Confirmar resultado de Comisión»: graba en cada expediente el resultado
     * (ID_ESTADO_COMITE) y el motivo (TL_MOTIVO_COMITE), todos en una misma transacción.
     */
    public void confirmarResultadoComision() {
        if (!this.habilitarSubirResultadoComision()) {
            this.mostrarMotivoNoSubirResultadoComision();
            return;
        }
        List<ComisionSeleccionDTO> pendientes = this.obtenerResultadosPendientesComision();
        if (pendientes == null || pendientes.isEmpty()) {
            AtlasMessageUtils.addErrorMessageFromBundle("resolucion.comision.seleccion.confirmar.caducado");
            PrimefacesUtils.ocultarPopupPF("dialogPrevisualizarResultadoComision");
            return;
        }
        try {
            this.expedienteService.guardarResultadoComision(this.idConvocatoria, pendientes);
            this.sesionResultadoComision().remove(this.claveSesionResultadoComision());
            log.info("MD-3226 resultado de la Comisión grabado: convocatoria {}, {} expedientes",
                    this.idConvocatoria, pendientes.size());
            AtlasMessageUtils.addInfoMessageFromBundle("resolucion.comision.seleccion.confirmar.ok");
            PrimefacesUtils.ocultarPopupPF("dialogPrevisualizarResultadoComision");
        } catch (ServiceException e) {
            log.error(e.getMessage(), e);
            AtlasMessageUtils.addErrorMessageFromBundle("resolucion.comision.seleccion.confirmar.ko");
        }
    }

    /** VMM 17/11/26 MD-3226: cierra la ventana de errores de la carga del Excel de la Comisión. */
    public void cerrarErroresResultadoComisionDialog() {
        this.erroresResultadoComision = new ArrayList<>();
        PrimefacesUtils.ocultarPopupPF("dialogErroresResultadoComision");
    }

    // VMM 17/11/26 MD-3226: cabeceras obligatorias del Excel exportado (las mismas que escribe
    // descargarExcelComisionSeleccion)
    private static final String CAB_COMISION_EXPEDIENTE = "Expediente";
    private static final String CAB_COMISION_NIF = "NIF";
    private static final String CAB_COMISION_PUNTUACION = "Nota";
    private static final String CAB_COMISION_ORDEN = "Orden";
    private static final String CAB_COMISION_AYUDA = "Ayuda concedida";
    private static final String CAB_COMISION_RESULTADO = "Resultado Comisión";
    private static final String CAB_COMISION_MOTIVO = "Motivo / observaciones";
    private static final String HOJA_COMISION = "Comisión de selección";

    /**
     * VMM 17/11/26 MD-3226: validaciones del Excel de la Comisión antes de actualizar nada:
     * <ol>
     * <li>Formato: plantilla exportada por SAII con las columnas obligatorias.</li>
     * <li>Identificación: el expediente existe en la convocatoria, está en el listado de la
     * Comisión (estado de propuesta de resolución) y no se repite.</li>
     * <li>Integridad: expediente, NIF, puntuación, orden y ayuda concedida coinciden con SAII.</li>
     * <li>Resultado: obligatorio y uno de los admitidos (estados 256 y 257).</li>
     * </ol>
     *
     * @param libro Excel cargado
     * @param filasValidas (salida) VMM 18/11/26: expedientes leídos con idEstadoComite, motivo y
     *            cuantía propuesta de SAII; solo vale si no hay errores
     * @return incumplimientos encontrados (vacío si el Excel es correcto)
     */
    private List<String> validarExcelResultadoComision(HSSFWorkbook libro,
            List<ComisionSeleccionDTO> filasValidas) {
        List<String> errores = new ArrayList<>();

        // 1. Formato de archivo
        HSSFSheet hoja = libro.getSheet(HOJA_COMISION);
        if (hoja == null || hoja.getRow(0) == null) {
            errores.add("El archivo no corresponde a la plantilla exportada por SAII (no contiene la hoja \""
                    + HOJA_COMISION + "\").");
            return errores;
        }
        DataFormatter formateador = new DataFormatter();
        Map<String, Integer> columnas = new HashMap<>();
        HSSFRow cabecera = hoja.getRow(0);
        for (int columna = 0; columna < cabecera.getLastCellNum(); columna++) {
            String texto = this.textoCelda(formateador, cabecera.getCell(columna));
            if (!texto.isEmpty() && !columnas.containsKey(texto)) {
                columnas.put(texto, columna);
            }
        }
        for (String obligatoria : Arrays.asList(CAB_COMISION_EXPEDIENTE, CAB_COMISION_NIF,
                CAB_COMISION_PUNTUACION, CAB_COMISION_ORDEN, CAB_COMISION_AYUDA,
                CAB_COMISION_RESULTADO, CAB_COMISION_MOTIVO)) {
            if (!columnas.containsKey(obligatoria)) {
                errores.add("Falta la columna obligatoria \"" + obligatoria + "\".");
            }
        }
        if (!errores.isEmpty()) {
            return errores;
        }

        // texto del catálogo -> idValor de los resultados admitidos (256 y 257)
        Map<String, Integer> resultadosComision = this.obtenerResultadosComision();
        Integer idDenegado = this.utilConstantes.getGlobalCatalogosValores()
                .get(Constantes.EstadoExpediente.PENDIENTE_PROPUESTA_RESOLUCION_DESESTIMADO_PROVISIONAL);
        if (resultadosComision.size() < 2 || !resultadosComision.containsValue(idDenegado)) {
            errores.add("No se han podido obtener los resultados admitidos de la Comisión.");
            return errores;
        }
        List<String> resultadosAdmitidos = new ArrayList<>(resultadosComision.keySet());
        // VMM 24/11/26 MD-3291: resultados que exigen Motivo / observaciones: Desestimado, Reserva y Suspenso
        Set<Integer> resultadosConMotivo = new HashSet<>(Arrays.asList(idDenegado,
                this.utilConstantes.getGlobalCatalogosValores()
                        .get(Constantes.EstadoExpediente.PENDIENTE_PROPUESTA_RESOLUCION_RESERVA_PROVISIONAL),
                this.utilConstantes.getGlobalCatalogosValores()
                        .get(Constantes.EstadoExpediente.PENDIENTE_PROPUESTA_RESOLUCION_SUSPENSO_PROVISIONAL)));
        resultadosConMotivo.remove(null);

        // datos vigentes en SAII: expedientes del listado de la Comisión y todos los de la convocatoria
        Map<String, ComisionSeleccionDTO> listado = new HashMap<>();
        for (ComisionSeleccionDTO expediente : this.obtenerListadoComisionSeleccion()) {
            listado.put(this.normalizar(expediente.getNumeroExpediente()), expediente);
        }
        Map<String, ComisionSeleccionDTO> convocatoria = new HashMap<>();
        for (ComisionSeleccionDTO expediente : this.expedienteDAO
                .listaComisionSeleccion(this.idConvocatoria, null)) {
            convocatoria.put(this.normalizar(expediente.getNumeroExpediente()), expediente);
        }

        Set<String> leidos = new HashSet<>();
        for (int numeroFila = 1; numeroFila <= hoja.getLastRowNum(); numeroFila++) {
            HSSFRow fila = hoja.getRow(numeroFila);
            if (fila == null) {
                continue;
            }
            String numeroExpediente = this.textoCelda(formateador,
                    fila.getCell(columnas.get(CAB_COMISION_EXPEDIENTE)));
            String resultado = this.textoCelda(formateador,
                    fila.getCell(columnas.get(CAB_COMISION_RESULTADO)));
            String nif = this.textoCelda(formateador, fila.getCell(columnas.get(CAB_COMISION_NIF)));
            if (numeroExpediente.isEmpty() && resultado.isEmpty() && nif.isEmpty()) {
                continue; // fila en blanco
            }
            String prefijo = "Fila " + (numeroFila + 1)
                    + (numeroExpediente.isEmpty() ? "" : " (expediente " + numeroExpediente + ")") + ": ";
            int erroresAntes = errores.size();
            String motivo = this.textoCelda(formateador, fila.getCell(columnas.get(CAB_COMISION_MOTIVO)));

            // 2. Identificación de expedientes
            if (numeroExpediente.isEmpty()) {
                errores.add(prefijo + "falta el número de expediente.");
                continue;
            }
            String clave = this.normalizar(numeroExpediente);
            if (!leidos.add(clave)) {
                errores.add(prefijo + "el expediente aparece más de una vez.");
                continue;
            }
            ComisionSeleccionDTO enSaii = listado.get(clave);
            if (enSaii == null) {
                ComisionSeleccionDTO enConvocatoria = convocatoria.get(clave);
                if (enConvocatoria == null) {
                    errores.add(prefijo + "el expediente no existe en la convocatoria.");
                } else {
                    errores.add(prefijo + "el expediente no está en estado de propuesta de resolución (estado actual: "
                            + this.valorExcel(enConvocatoria.getDsEstado()) + ").");
                }
                continue;
            }

            // 3. Integridad de datos de origen
            if (!this.normalizar(nif).equals(this.normalizar(enSaii.getNif()))) {
                errores.add(prefijo + "el NIF (" + nif + ") no coincide con el de SAII ("
                        + this.valorExcel(enSaii.getNif()) + ").");
            }
            this.compararNumeroComision(errores, prefijo, CAB_COMISION_PUNTUACION,
                    fila.getCell(columnas.get(CAB_COMISION_PUNTUACION)), formateador,
                    enSaii.getPuntuacion() == null ? null : BigDecimal.valueOf(enSaii.getPuntuacion()));
            this.compararNumeroComision(errores, prefijo, CAB_COMISION_ORDEN,
                    fila.getCell(columnas.get(CAB_COMISION_ORDEN)), formateador,
                    enSaii.getOrden() == null ? null : BigDecimal.valueOf(enSaii.getOrden()));
            this.compararNumeroComision(errores, prefijo, CAB_COMISION_AYUDA,
                    fila.getCell(columnas.get(CAB_COMISION_AYUDA)), formateador,
                    enSaii.getCuantiaPropuesta() == null ? null
                            : BigDecimal.valueOf(enSaii.getCuantiaPropuesta()));

            // 4. Resultado obligatorio y válido
            if (resultado.isEmpty()) {
                errores.add(prefijo + "falta el Resultado Comisión.");
            } else if (!resultadosAdmitidos.contains(resultado)) {
                errores.add(prefijo + "el Resultado Comisión \"" + resultado
                        + "\" no es válido; debe ser uno de: " + String.join(" / ", resultadosAdmitidos) + ".");
            } else if (resultadosConMotivo.contains(resultadosComision.get(resultado)) && motivo.isEmpty()) {
                // 6. Motivo de denegación (VMM 17/11/26 MD-3226); VMM 24/11/26 MD-3291: también Reserva y Suspenso
                errores.add(prefijo + "el resultado es \"" + resultado
                        + "\" y no se ha informado el Motivo / observaciones.");
            }
            // VMM 18/11/26 MD-3226: el motivo se graba en TL_MOTIVO_COMITE VARCHAR2(2000)
            if (motivo.getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 2000) {
                errores.add(prefijo + "el Motivo / observaciones supera la longitud máxima (2000).");
            }

            if (errores.size() == erroresAntes) {
                ComisionSeleccionDTO valida = new ComisionSeleccionDTO();
                valida.setIdExpediente(enSaii.getIdExpediente());
                valida.setNumeroExpediente(enSaii.getNumeroExpediente());
                valida.setCuantiaPropuesta(enSaii.getCuantiaPropuesta());
                valida.setIdEstadoComite(resultadosComision.get(resultado));
                valida.setDsEstadoComite(resultado);
                valida.setMotivo(motivo);
                filasValidas.add(valida);
            }
        }

        if (leidos.isEmpty() && errores.isEmpty()) {
            errores.add("El archivo no contiene ningún expediente.");
        }
        return errores;
    }

    /**
     * VMM 17/11/26 MD-3226: compara un dato numérico del Excel con el vigente en SAII (al céntimo).
     */
    private void compararNumeroComision(List<String> errores, String prefijo, String columna,
            Cell celda, DataFormatter formateador, BigDecimal valorSaii) {
        BigDecimal valorExcel;
        try {
            valorExcel = this.numeroCelda(formateador, celda);
        } catch (NumberFormatException e) {
            errores.add(prefijo + "el valor de \"" + columna + "\" ("
                    + this.textoCelda(formateador, celda) + ") no es numérico.");
            return;
        }
        boolean iguales = valorExcel == null ? valorSaii == null
                : valorSaii != null && valorExcel.setScale(2, RoundingMode.HALF_UP)
                        .compareTo(valorSaii.setScale(2, RoundingMode.HALF_UP)) == 0;
        if (!iguales) {
            errores.add(prefijo + "\"" + columna + "\" no coincide con SAII (Excel: "
                    + (valorExcel == null ? "vacío" : valorExcel.toPlainString()) + ", SAII: "
                    + (valorSaii == null ? "vacío" : valorSaii.toPlainString()) + ").");
        }
    }

    /** VMM 17/11/26 MD-3226: texto de una celda tal como se ve en el Excel, sin espacios extremos. */
    private String textoCelda(DataFormatter formateador, Cell celda) {
        return celda == null ? "" : formateador.formatCellValue(celda).trim();
    }

    /**
     * VMM 17/11/26 MD-3226: valor numérico de una celda (numérica o texto con coma o punto decimal).
     *
     * @return null si está vacía
     * @throws NumberFormatException si el texto no es un número
     */
    private BigDecimal numeroCelda(DataFormatter formateador, Cell celda) {
        if (celda == null) {
            return null;
        }
        try {
            return BigDecimal.valueOf(celda.getNumericCellValue());
        } catch (IllegalStateException e) {
            // no es una celda numérica: se interpreta su texto
            String texto = this.textoCelda(formateador, celda);
            if (texto.isEmpty()) {
                return null;
            }
            if (texto.contains(",")) {
                texto = texto.replace(".", "").replace(",", ".");
            }
            return new BigDecimal(texto);
        }
    }

    /** VMM 17/11/26 MD-3226: para comparar números de expediente y NIF sin espacios ni mayúsculas. */
    private String normalizar(String valor) {
        return valor == null ? "" : valor.trim().toUpperCase();
    }

    /** VMM 17/11/26 MD-3226: clave con la que se protege la hoja del Excel de la Comisión. */
    private static final String CLAVE_PROTECCION_EXCEL_COMISION = "SAIIComision";

    /**
     * VMM 18/11/26 MD-3226: nombre del Excel de la Comisión de selección:
     * Expedientes_comision_seleccion_<cdAcronimo de la convocatoria>.
     */
    private String nombreFicheroComisionSeleccion() {
        String acronimo = null;
        if (this.convocatoriasBean != null && this.convocatoriasBean.getConvocatoriaDTO() != null
                && this.idConvocatoria.equals(this.convocatoriasBean.getConvocatoriaDTO().getIdConvocatoria())) {
            acronimo = this.convocatoriasBean.getConvocatoriaDTO().getCdAcronimo();
        }
        if (acronimo == null || acronimo.trim().isEmpty()) {
            try {
                ConvocatoriaDTO convocatoria = this.convocatoriaService.buscarId(this.idConvocatoria);
                acronimo = convocatoria != null ? convocatoria.getCdAcronimo() : null;
            } catch (ServiceException e) {
                log.error(e.getMessage(), e);
            }
        }
        String nombre = "Expedientes_comision_seleccion";
        return acronimo == null || acronimo.trim().isEmpty() ? nombre
                : nombre + "_" + acronimo.trim().replaceAll("[^A-Za-z0-9._-]+", "_");
    }

    /**
     * Exporta a Excel los expedientes de la Comisión de selección. Las columnas Resultado Comisión
     * y Motivo / observaciones son las que debe completar la Comisión; el resto de la hoja va
     * protegida (MD-3226).
     */
    public void descargarExcelComisionSeleccion() {
        if (this.idConvocatoria == null) {
            AtlasMessageUtils.addErrorMessageFromBundle(
                    ConstantesWeb.Mensajes.DOCUMENTO_MENSAJE_DESCARGAR_KO);
            return;
        }

        try (ByteArrayOutputStream salida = new ByteArrayOutputStream();
                HSSFWorkbook libro = new HSSFWorkbook()) {
            List<ComisionSeleccionDTO> expedientes = this.obtenerListadoComisionSeleccion();

            List<Integer> idsExpediente = new ArrayList<>();
            for (ComisionSeleccionDTO expediente : expedientes) {
                idsExpediente.add(expediente.getIdExpediente());
            }
            ComisionImportesDTO importes = this.expedienteDAO
                    .obtenerImportesComisionSeleccion(idsExpediente);

            HSSFSheet hoja = libro.createSheet("Comisión de selección");

            HSSFCellStyle estiloImporte = libro.createCellStyle();
            estiloImporte.setDataFormat(libro.createDataFormat().getFormat("#,##0.00"));
            HSSFCellStyle estiloCabecera = libro.createCellStyle();
            estiloCabecera.setFont(this.fuenteNegrita(libro));
            HSSFCellStyle estiloCabeceraSolicitado = this.estiloCabeceraColor(libro,
                    IndexedColors.YELLOW);
            HSSFCellStyle estiloCabeceraConcedido = this.estiloCabeceraColor(libro,
                    IndexedColors.LIGHT_ORANGE);
            // VMM 17/11/26 MD-3226: la hoja va protegida; solo se desbloquean las celdas de las dos
            // últimas columnas (Resultado Comisión y Motivo / observaciones), que rellena el gestor
            HSSFCellStyle estiloEditable = libro.createCellStyle();
            estiloEditable.setLocked(false);
            estiloEditable.setDataFormat(libro.createDataFormat().getFormat("@"));

            // Cabeceras: datos del expediente, desglose de lo solicitado, desglose de lo
            // financiable/concedido y, al final, el crédito acumulado y las columnas de la Comisión
            List<String> cabeceras = new ArrayList<>(Arrays.asList("Línea",
                    "Nombre empresa / solicitante", "Expediente", "NIF", CAB_COMISION_PUNTUACION, "Orden"));
            int columnaInicioSolicitado = cabeceras.size();
            cabeceras.addAll(this.cabecerasDesgloseComision("SOL", "TOTAL SOLICITADO", importes));
            int columnaInicioConcedido = cabeceras.size();
            cabeceras.addAll(this.cabecerasDesgloseComision("CONC", "TOTAL CONCEDIDO", importes));
            int columnaFinConcedido = cabeceras.size();
            cabeceras.addAll(Arrays.asList("Ayuda solicitada", "Ayuda concedida", "Crédito acumulado", "Estado",
                    // VMM 18/11/26 MD-3226: estados de las revisiones, solo en el Excel
                    "Rev. administrativa", "Rev. requisitos", "Rev. evaluación", "Rev. financiación",
                    "Resultado Comisión", "Motivo / observaciones"));

            HSSFRow cabecera = hoja.createRow(0);
            for (int columna = 0; columna < cabeceras.size(); columna++) {
                HSSFCell celda = cabecera.createCell(columna);
                celda.setCellValue(cabeceras.get(columna));
                if (columna >= columnaInicioSolicitado && columna < columnaInicioConcedido) {
                    celda.setCellStyle(estiloCabeceraSolicitado);
                } else if (columna >= columnaInicioConcedido && columna < columnaFinConcedido) {
                    celda.setCellStyle(estiloCabeceraConcedido);
                } else {
                    celda.setCellStyle(estiloCabecera);
                }
            }

            int numeroFila = 1;
            for (ComisionSeleccionDTO expediente : expedientes) {
                HSSFRow fila = hoja.createRow(numeroFila++);
                int columna = 0;
                fila.createCell(columna++).setCellValue(this.valorExcel(expediente.getLinea()));
                fila.createCell(columna++).setCellValue(this.valorExcel(expediente.getNombreEmpresa()));
                fila.createCell(columna++).setCellValue(this.valorExcel(expediente.getNumeroExpediente()));
                fila.createCell(columna++).setCellValue(this.valorExcel(expediente.getNif()));
                if (expediente.getPuntuacion() != null) {
                    fila.createCell(columna).setCellValue(expediente.getPuntuacion());
                }
                columna++;
                fila.createCell(columna++).setCellValue(expediente.getOrden());

                columna = this.escribirDesgloseComision(fila, columna, estiloImporte, importes,
                        importes.getSolicitado().get(expediente.getIdExpediente()));
                columna = this.escribirDesgloseComision(fila, columna, estiloImporte, importes,
                        importes.getConcedido().get(expediente.getIdExpediente()));

                if (expediente.getAyudaSolicitada() != null) {
                    HSSFCell celdaAyudaSol = fila.createCell(columna);
                    celdaAyudaSol.setCellValue(expediente.getAyudaSolicitada());
                    celdaAyudaSol.setCellStyle(estiloImporte);
                }
                columna++;
                if (expediente.getCuantiaPropuesta() != null) {
                    HSSFCell celdaAyuda = fila.createCell(columna);
                    celdaAyuda.setCellValue(expediente.getCuantiaPropuesta());
                    celdaAyuda.setCellStyle(estiloImporte);
                }
                columna++;
                HSSFCell celdaCredito = fila.createCell(columna++);
                celdaCredito.setCellValue(expediente.getCreditoAcumulado());
                celdaCredito.setCellStyle(estiloImporte);
                fila.createCell(columna++).setCellValue(this.valorExcel(expediente.getDsEstado()));
                fila.createCell(columna++).setCellValue(this.valorExcel(expediente.getDsEstadoRevAdmin()));
                fila.createCell(columna++).setCellValue(this.valorExcel(expediente.getDsEstadoRevRequi()));
                fila.createCell(columna++).setCellValue(this.valorExcel(expediente.getDsEstadoRevEval()));
                fila.createCell(columna++).setCellValue(this.valorExcel(expediente.getDsEstadoRevFinan()));
                // VMM 17/11/26 MD-3226: Resultado Comisión y Motivo son las únicas celdas desbloqueadas
                HSSFCell celdaResultado = fila.createCell(columna++);
                celdaResultado.setCellValue(this.valorExcel(expediente.getResultadoComision()));
                celdaResultado.setCellStyle(estiloEditable);
                HSSFCell celdaMotivo = fila.createCell(columna);
                celdaMotivo.setCellValue(this.valorExcel(expediente.getMotivo()));
                celdaMotivo.setCellStyle(estiloEditable);
            }

            for (int columna = 0; columna < cabeceras.size(); columna++) {
                hoja.autoSizeColumn(columna);
            }

            // Resultado Comisión: desplegable en cada celda con los resultados posibles
            // (VMM 24/11/26 MD-3291: Concedido, Desestimado, Reserva y Suspenso)
            String[] opcionesResultado = this.obtenerOpcionesResultadoComision();
            if (opcionesResultado.length > 0 && !expedientes.isEmpty()) {
                int columnaResultado = cabeceras.indexOf("Resultado Comisión");
                DataValidationHelper ayudanteValidacion = hoja.getDataValidationHelper();
                DataValidationConstraint listaResultados = ayudanteValidacion
                        .createExplicitListConstraint(opcionesResultado);
                DataValidation validacion = ayudanteValidacion.createValidation(listaResultados,
                        new CellRangeAddressList(1, expedientes.size(), columnaResultado,
                                columnaResultado));
                validacion.setShowErrorBox(true);
                validacion.createErrorBox("Valor no válido",
                        "Seleccione uno de los resultados de la lista.");
                hoja.addValidationData(validacion);

                // que quepa el texto más largo de la lista
                int caracteres = 0;
                for (String opcion : opcionesResultado) {
                    caracteres = Math.max(caracteres, opcion.length());
                }
                hoja.setColumnWidth(columnaResultado, Math.min(255 * 256,
                        Math.max(hoja.getColumnWidth(columnaResultado), (caracteres + 2) * 256)));
            }

            // VMM 17/11/26 MD-3226: proteger la hoja (lo bloqueado no se puede modificar)
            hoja.protectSheet(CLAVE_PROTECCION_EXCEL_COMISION);

            libro.write(salida);
            UtilesWeb.openFile(salida.toByteArray(), Constantes.Extensiones.XLS,
                    this.nombreFicheroComisionSeleccion()); // VMM 18/11/26 MD-3226
        } catch (IOException e) {
            AtlasMessageUtils.addErrorMessageFromBundle(
                    ConstantesWeb.Mensajes.DOCUMENTO_MENSAJE_DESCARGAR_KO);
            log.error(e.getMessage(), e);
        }
    }

//    /**
//     * 
//     */
//    public void cargarFicheroDefinitivo() {
//
//        try {
//            Integer tramite = null;
//
//            if (this.archivoResolucionDefinitiva.getFileName() != null) {
//                this.resolucionBean.prepararMetadatosFica(this.archivoResolucionDefinitiva,
//                        Constantes.TipoDocumento.RESOLUCION_CONVOCATORIA_DEFINITIVO, tramite);
//                this.expedienteDocDTO = this.expedienteDocService.subirDocumentoFica(this.expedienteDocDTO);
//                this.resolucionBean.guardarDocumento();
//                this.mostrarMensajeElegirFichero = Boolean.FALSE;
//            } else {
//                this.mostrarMensajeElegirFichero = Boolean.TRUE;
//                PrimefacesUtils.mostrarPopupPF("dialogSubirResolucionDefinitiva");
//            }
//
//        } catch (ServiceException e) {
//            AtlasMessageUtils
//                    .addErrorMessageFromBundle(ConstantesWeb.Mensajes.DOCUMENTO_MENSAJE_SUBIDA_KO);
//            log.error(e.getMessage());
//        }
//    }
//    
    public void cargarFicheroDefinitivo() {

        try {
            Integer tramite = null;

            if (this.archivoResolucionDefinitiva.getFileName() != null) {
                this.prepararMetadatosFica(this.archivoResolucionDefinitiva,
                        utilConstantes.getGlobalCatalogosValores().get(Constantes.TipoDocumento.RESOLUCION_CONVOCATORIA_DEFINITIVO), tramite);
                this.expedienteDocDTO = this.expedienteDocService
                        .subirDocumentoFica(this.expedienteDocDTO);
                this.guardarDocumento();

//                this.recuperarValoresVariablesExpediente(this.expedienteBean.getExpedienteDTO());
                this.mostrarMensajeElegirFichero = Boolean.FALSE;
            } else {
                this.mostrarMensajeElegirFichero = Boolean.TRUE;
                PrimefacesUtils.mostrarPopupPF("dialogSubirResolucionDefinitiva");
            }
        } catch (ServiceException e) {
            AtlasMessageUtils
                    .addErrorMessageFromBundle(ConstantesWeb.Mensajes.DOCUMENTO_MENSAJE_SUBIDA_KO);
            log.error(e.getMessage());
        }
    }
    
    
    /**
     * Obtiene los expedientes concedidos definitivos aceptados de la resolución de concesión.
     *
     * @param index primer elemento de la página
     * @param pageSize número de elementos de la página
     * @param orderBean orden del listado
     * @param filtros filtros del listado
     * @return listado paginado de expedientes de concesión
     */
    public AtlasListAndCount<ResolucionConcesionDTO> obtenerExpedientesResolucionConcesion(
            final int index, final int pageSize, Object orderBean, Object filtros) {
        List<ResolucionConcesionDTO> listado = new ArrayList<>();

        if (this.idConvocatoria != null) {
            // VMM 01/12/26 MD-3320: listado "Orden de concesion - Concedidos"
            listado = this.listadoOrdenConcesionConcedidos();
        }
        return this.paginarResolucionConcesion(listado, index, pageSize);
    }

    /**
     * VMM 01/12/26 MD-3320: listado "Orden de concesion - Denegados" de la subpestana Resolucion de
     * concesion (solo consulta).
     */
    public AtlasListAndCount<ResolucionConcesionDTO> obtenerExpedientesResolucionConcesionDenegados(
            final int index, final int pageSize, Object orderBean, Object filtros) {
        List<ResolucionConcesionDTO> listado = new ArrayList<>();
        if (this.idConvocatoria != null) {
            listado = this.listadoOrdenConcesionDenegados();
        }
        return this.paginarResolucionConcesion(listado, index, pageSize);
    }

    /** VMM 01/12/26 MD-3320: pagina en memoria los listados de la resolucion de concesion */
    private AtlasListAndCount<ResolucionConcesionDTO> paginarResolucionConcesion(
            List<ResolucionConcesionDTO> listado, final int index, final int pageSize) {
        AtlasListAndCount<ResolucionConcesionDTO> resultado = new AtlasListAndCount<>();
        resultado.setTotal(listado.size());
        if (pageSize < 0) {
            resultado.setResultados(listado);
        } else if (index < listado.size()) {
            resultado.setResultados(new ArrayList<>(
                    listado.subList(index, Math.min(index + pageSize, listado.size()))));
        } else {
            resultado.setResultados(new ArrayList<>());
        }
        return resultado;
    }
    
    
    /**
     * 
     * @return
     */
    public Boolean habilitarBotonDescargarDefinitivo() {

        Boolean habilitar = Boolean.FALSE;

        ExpedienteDocDTO expeDocDTO = getExpedienteDocDTO(
                utilConstantes.getGlobalCatalogosValores().get(Constantes.TipoDocumento.RESOLUCION_CONVOCATORIA_DEFINITIVO));
        if (expeDocDTO != null && expeDocDTO.getCdFica() != null) {
            habilitar = Boolean.TRUE;
        }
        if (Boolean.TRUE.equals(this.infoUsuarioBean.getRolGestorExterno())) { //MD-2563 incluimos que no puedan acceder a estas acciones los gestores ext)
            habilitar = Boolean.FALSE;
        }

        return habilitar;

    }
    
    
    /**
     * 
     * @return
     */
    public Boolean habilitarBotonDescargarProvisional() {

        Boolean habilitar = Boolean.FALSE;

        ExpedienteDocDTO expeDocDTO = getExpedienteDocDTO(
                utilConstantes.getGlobalCatalogosValores().get(Constantes.TipoDocumento.RESOLUCION_CONVOCATORIA_PROVISIONAL));
        if (expeDocDTO != null && expeDocDTO.getCdFica() != null) {
            habilitar = Boolean.TRUE;
        }
        if (Boolean.TRUE.equals(this.infoUsuarioBean.getRolGestorExterno())) { //MD-2563 incluimos que no puedan acceder a estas acciones los gestores ext)
            habilitar = Boolean.FALSE;
        }

        return habilitar;

    }

    
    /**
     * 
     */
    public void descargaFicheroDefinitivo() {

        try {

            ExpedienteDocDTO expeDocDTO = getExpedienteDocDTO(
                    utilConstantes.getGlobalCatalogosValores().get(Constantes.TipoDocumento.RESOLUCION_CONVOCATORIA_DEFINITIVO));
            if (expeDocDTO != null && expeDocDTO.getCdFica() != null) {
                FicaFichero ficaFichero = this.ficaService.recuperar(expeDocDTO.getCdFica());
                UtilesWeb.openFile(ficaFichero.getDatosFichero(), ficaFichero.getExtension(),
                        FilenameUtils.removeExtension(ficaFichero.getNombreFichero()));
            } else {
                AtlasMessageUtils.addErrorMessageFromBundle(
                        ConstantesWeb.Mensajes.DOCUMENTO_MENSAJE_DESCARGAR_KO);
            }

        } catch (ServiceException e) {

            AtlasMessageUtils.addErrorMessageFromBundle(
                    ConstantesWeb.Mensajes.DOCUMENTO_MENSAJE_DESCARGAR_KO);
            log.error(e.getMessage());

        }

    }

    /**
     * 
     */
    public void descargaFicheroProvisional() {

        try {

            ExpedienteDocDTO expeDocDTO = getExpedienteDocDTO(
                    utilConstantes.getGlobalCatalogosValores().get(Constantes.TipoDocumento.RESOLUCION_CONVOCATORIA_PROVISIONAL));
            if (expeDocDTO != null && expeDocDTO.getCdFica() != null) {
                FicaFichero ficaFichero = this.ficaService.recuperar(expeDocDTO.getCdFica());
                UtilesWeb.openFile(ficaFichero.getDatosFichero(), ficaFichero.getExtension(),
                        FilenameUtils.removeExtension(ficaFichero.getNombreFichero()));
            } else {
                AtlasMessageUtils.addErrorMessageFromBundle(
                        ConstantesWeb.Mensajes.DOCUMENTO_MENSAJE_DESCARGAR_KO);
            }

        } catch (ServiceException e) {

            AtlasMessageUtils.addErrorMessageFromBundle(
                    ConstantesWeb.Mensajes.DOCUMENTO_MENSAJE_DESCARGAR_KO);
            log.error(e.getMessage());

        }

    }
    
    /**
     * Obtiene las propuestas definitivas, provisionales y los expedientes excluidos definitivos.
     *
     * @param index primer elemento de la página
     * @param pageSize número de elementos de la página
     * @param orderBean orden del listado
     * @param filtros filtros del listado
     * @return listado paginado de expedientes de exclusión
     */
    public AtlasListAndCount<ResolucionExclusionDesistimientoDTO> obtenerExcluidosDefinitivos(
            final int index, final int pageSize, Object orderBean, Object filtros) {
        return this.obtenerResolucionExclusionDesistimiento(index, pageSize,
                Arrays.asList(Constantes.EstadoExpediente.PROPUESTA_RESOLUCION_EXCLUSION_DEFINITIVO,
                        Constantes.EstadoExpediente.EXCLUIDOS_PROVISIONAL,
                        Constantes.EstadoExpediente.EXCLUIDO));
    }

    /**
     * Obtiene las propuestas definitivas, provisionales y los expedientes desistidos definitivos.
     *
     * @param index primer elemento de la página
     * @param pageSize número de elementos de la página
     * @param orderBean orden del listado
     * @param filtros filtros del listado
     * @return listado paginado de expedientes de desistimiento
     */
    public AtlasListAndCount<ResolucionExclusionDesistimientoDTO> obtenerDesistidosDefinitivos(
            final int index, final int pageSize, Object orderBean, Object filtros) {
        return this.obtenerResolucionDesistimiento(index, pageSize,
                Arrays.asList(Constantes.EstadoExpediente.PROPUESTA_RESOLUCION_DESISTIMIENTO_DEFINITIVO,
                        Constantes.EstadoExpediente.DESISTIDO_PROVISIONAL,
                        Constantes.EstadoExpediente.DESISTIDO));
    }

    /**
     * Obtiene y pagina los expedientes de los estados visibles de la convocatoria.
     * Esta selección no se utiliza para subir documentos ni enviar a Portafirmas.
     *
     * @param index primer elemento de la página
     * @param pageSize número de elementos de la página
     * @param estados constantes de los estados visibles del expediente
     * @return listado paginado de expedientes
     */
    private AtlasListAndCount<ResolucionExclusionDesistimientoDTO> obtenerResolucionExclusionDesistimiento(
            int index, int pageSize, List<Integer> estados) {
        AtlasListAndCount<ResolucionExclusionDesistimientoDTO> resultado = new AtlasListAndCount<>();
        List<ResolucionExclusionDesistimientoDTO> listado = new ArrayList<>();

        if (this.idConvocatoria != null) {
            List<Integer> idsEstado = new ArrayList<>();
            for (Integer estado : estados) {
                Integer idEstado = this.utilConstantes.getGlobalCatalogosValores().get(estado);
                idsEstado.add(idEstado);
            }
            
            Integer idEstadoPendRevisionAleg = this.utilConstantes.getGlobalCatalogosValores()
                    .get(Constantes.EstadoExpediente.PENDIENTE_REVISION_ALEGACIONES);

            Integer idEstadoExclProvis = this.utilConstantes.getGlobalCatalogosValores()
                    .get(Constantes.EstadoExpediente.EXCLUIDOS_PROVISIONAL);
            
            
            
            List<ResolucionExclusionDesistimientoDTO> expedientes = this.expedienteDAO
                    .listaResolucionExclusionDesistimiento(this.idConvocatoria,
                            idsEstado, Constantes.Cata.REQUISITOS, idEstadoPendRevisionAleg, idEstadoExclProvis);
            listado = this.agruparMotivos(expedientes);
        }

        resultado.setTotal(listado.size());
        if (pageSize < 0) {
            resultado.setResultados(listado);
        } else if (index < listado.size()) {
            resultado.setResultados(new ArrayList<>(
                    listado.subList(index, Math.min(index + pageSize, listado.size()))));
        } else {
            resultado.setResultados(new ArrayList<>());
        }
        return resultado;
    }
    
    
    private AtlasListAndCount<ResolucionExclusionDesistimientoDTO> obtenerResolucionDesistimiento(
            int index, int pageSize, List<Integer> estados) {
        AtlasListAndCount<ResolucionExclusionDesistimientoDTO> resultado = new AtlasListAndCount<>();
        List<ResolucionExclusionDesistimientoDTO> listado = new ArrayList<>();

        if (this.idConvocatoria != null) {
            List<Integer> idsEstado = new ArrayList<>();
            for (Integer estado : estados) {
                Integer idEstado = this.utilConstantes.getGlobalCatalogosValores().get(estado);
                idsEstado.add(idEstado);
            }
            
            Integer idEstadoPendRevisionAleg = this.utilConstantes.getGlobalCatalogosValores()
                    .get(Constantes.EstadoExpediente.PENDIENTE_REVISION_ALEGACIONES);

            Integer idEstadoExclProvis = this.utilConstantes.getGlobalCatalogosValores()
                    .get(Constantes.EstadoExpediente.DESISTIDO_PROVISIONAL);
            
            
            List<ResolucionExclusionDesistimientoDTO> expedientes = this.expedienteDAO
                    .listaResolucionDesistimiento(this.idConvocatoria, idsEstado, idEstadoPendRevisionAleg, idEstadoExclProvis);
            listado = this.agruparMotivos(expedientes);
        }

        resultado.setTotal(listado.size());
        if (pageSize < 0) {
            resultado.setResultados(listado);
        } else if (index < listado.size()) {
            resultado.setResultados(new ArrayList<>(
                    listado.subList(index, Math.min(index + pageSize, listado.size()))));
        } else {
            resultado.setResultados(new ArrayList<>());
        }
        return resultado;
    }

    /**
     * Agrupa en una sola fila los distintos requisitos incumplidos por un
     * expediente.
     *
     * @param listado listado con una fila por requisito incumplido
     * @return listado con una fila por expediente
     */
    private List<ResolucionExclusionDesistimientoDTO> agruparMotivos(
            List<ResolucionExclusionDesistimientoDTO> listado) {
        Map<Integer, ResolucionExclusionDesistimientoDTO> expedientes = new LinkedHashMap<>();
        for (ResolucionExclusionDesistimientoDTO elemento : listado) {
            ResolucionExclusionDesistimientoDTO expediente = expedientes.get(elemento.getIdExpediente());
            if (expediente == null) {
                expedientes.put(elemento.getIdExpediente(), elemento);
            } else if (elemento.getCodigoMotivo() != null) {
                if (expediente.getCodigoMotivo() == null) {
                    expediente.setCodigoMotivo(elemento.getCodigoMotivo());
                } else if (!("," + expediente.getCodigoMotivo().replace(", ", ",") + ",")
                        .contains("," + elemento.getCodigoMotivo() + ",")) {
                    expediente.setCodigoMotivo(
                            expediente.getCodigoMotivo() + ", " + elemento.getCodigoMotivo());
                }
            }
        }
        return new ArrayList<>(expedientes.values());
    }
    
    /**
     * Indica si hay exclusiones provisionales o alegaciones de exclusión pendientes.
     */
    public boolean isHayExcluidosProvisionales() {
        this.consultarEstadosProvisionalesResolucion();
        Integer idEstado = this.utilConstantes.getGlobalCatalogosValores()
                .get(Constantes.EstadoExpediente.EXCLUIDOS_PROVISIONAL);
        return this.estadosProvisionalesResolucion.contains(idEstado);
    }

    /**
     * Consulta los bloqueos por provisionales y alegaciones pendientes una vez por petición.
     */
    private void consultarEstadosProvisionalesResolucion() {
        if (this.idConvocatoria == null
                || this.idConvocatoria.equals(this.idConvocatoriaProvisionalesConsultados)) {
            if (this.estadosProvisionalesResolucion == null) {
                this.estadosProvisionalesResolucion = new ArrayList<>();
            }
            return;
        }
        this.idConvocatoriaProvisionalesConsultados = this.idConvocatoria;
        this.estadosProvisionalesResolucion = new ArrayList<>();
        this.errorConsultaProvisionalesResolucion = false;
        try {
            Integer idExcluidoProvisional = this.utilConstantes.getGlobalCatalogosValores()
                    .get(Constantes.EstadoExpediente.EXCLUIDOS_PROVISIONAL);
            Integer idDesistidoProvisional = this.utilConstantes.getGlobalCatalogosValores()
                    .get(Constantes.EstadoExpediente.DESISTIDO_PROVISIONAL);
            Integer idEstadoPendRevisionAleg = this.utilConstantes.getGlobalCatalogosValores()
                    .get(Constantes.EstadoExpediente.PENDIENTE_REVISION_ALEGACIONES);
            List<Integer> idsEstado = Arrays.asList(idExcluidoProvisional, idDesistidoProvisional);
            List<Integer> estados = this.expedienteDAO.obtenerEstadosProvisionalesResolucion(
                    this.idConvocatoria, idsEstado, idEstadoPendRevisionAleg);
            this.estadosProvisionalesResolucion = estados;
        } catch (RuntimeException e) {
            this.errorConsultaProvisionalesResolucion = true;
            log.error("Error consultando los estados provisionales de la convocatoria "
                    + this.idConvocatoria, e);
        }
    }
    
    /**
     * Indica si hay desistimientos provisionales o alegaciones de desistimiento pendientes.
     */
    public boolean isHayDesistidosProvisionales() {
        this.consultarEstadosProvisionalesResolucion();
        Integer idEstado = this.utilConstantes.getGlobalCatalogosValores()
                .get(Constantes.EstadoExpediente.DESISTIDO_PROVISIONAL);
        return this.estadosProvisionalesResolucion.contains(idEstado);
    }

    public boolean isErrorConsultaProvisionalesResolucion() {
        this.consultarEstadosProvisionalesResolucion();
        return this.errorConsultaProvisionalesResolucion;
    }
    
    
    
    
    
    
    
    
    
    /**
     * Obtiene las propuestas concedido provisionales
     *
     * @param index primer elemento de la página
     * @param pageSize número de elementos de la página
     * @param orderBean orden del listado
     * @param filtros filtros del listado
     * @return listado paginado de expedientes de exclusión
     */
    public AtlasListAndCount<PropuestaResolucionDTO> obtenerConcedidoProvisional(final int index,
            final int pageSize, Object orderBean, Object filtros) {
        return this.obtenerResolucionProvisionalComite(index, pageSize,
                Collections.singletonList(
                        Constantes.EstadoExpediente.PENDIENTE_PROPUESTA_RESOLUCION_CONCEDIDO_PROVISIONAL)); // 256
    }
    
    /**
     * Obtiene y pagina los expedientes de los estados visibles de la convocatoria.
     * Esta selección no se utiliza para subir documentos ni enviar a Portafirmas.
     *
     * @param index primer elemento de la página
     * @param pageSize número de elementos de la página
     * @param estados constantes de los estados visibles del expediente
     * @return listado paginado de expedientes
     */
    private AtlasListAndCount<PropuestaResolucionDTO> obtenerResolucionConcedidoProvisional(
            int index, int pageSize, List<Integer> estados) {
        AtlasListAndCount<PropuestaResolucionDTO> resultado = new AtlasListAndCount<>();
        List<PropuestaResolucionDTO> listado = new ArrayList<>();

        if (this.idConvocatoria != null) {
            List<Integer> idsEstado = new ArrayList<>();
            for (Integer estado : estados) {
                Integer idEstado = this.utilConstantes.getGlobalCatalogosValores().get(estado);
                idsEstado.add(idEstado);
            }
            
            List<PropuestaResolucionDTO> expedientes = this.expedienteDAO
                    .listaPropuestaResolucion(this.idConvocatoria, idsEstado);
            listado = this.agruparMotivosPropuestaResolucion(expedientes);

            // Rellenar ayudaConcedida desde SAII_EXPEDIENTE_PRESUP
            if (!listado.isEmpty()) {
                List<Integer> idsExpediente = new ArrayList<>();
                for (PropuestaResolucionDTO item : listado) {
                    idsExpediente.add(item.getIdExpediente());
                }
                Map<Integer, Double> ayudas = this.expedienteDAO
                        .obtenerAyudaConcedidaPorExpedientes(idsExpediente);
                for (PropuestaResolucionDTO item : listado) {
                    item.setAyudaConcedida(ayudas.get(item.getIdExpediente()));
                }
            }
        }

        resultado.setTotal(listado.size());
        if (pageSize < 0) {
            resultado.setResultados(listado);
        } else if (index < listado.size()) {
            resultado.setResultados(new ArrayList<>(
                    listado.subList(index, Math.min(index + pageSize, listado.size()))));
        } else {
            resultado.setResultados(new ArrayList<>());
        }
        return resultado;
    }

    
    /**
     * Agrupa en una sola fila los distintos requisitos incumplidos por un
     * expediente.
     *
     * @param listado listado con una fila por requisito incumplido
     * @return listado con una fila por expediente
     */
    private List<PropuestaResolucionDTO> agruparMotivosPropuestaResolucion(
            List<PropuestaResolucionDTO> listado) {
        Map<Integer, PropuestaResolucionDTO> expedientes = new LinkedHashMap<>();
        for (PropuestaResolucionDTO elemento : listado) {
            PropuestaResolucionDTO expediente = expedientes.get(elemento.getIdExpediente());
            if (expediente == null) {
                expedientes.put(elemento.getIdExpediente(), elemento);
            } else if (elemento.getCodigoMotivo() != null) {
                if (expediente.getCodigoMotivo() == null) {
                    expediente.setCodigoMotivo(elemento.getCodigoMotivo());
                } else if (!("," + expediente.getCodigoMotivo().replace(", ", ",") + ",")
                        .contains("," + elemento.getCodigoMotivo() + ",")) {
                    expediente.setCodigoMotivo(
                            expediente.getCodigoMotivo() + ", " + elemento.getCodigoMotivo());
                }
            }
        }
        return new ArrayList<>(expedientes.values());
    }
    
    /**
     * Obtiene las propuestas desistidos provisionales
     *
     * @param index primer elemento de la página
     * @param pageSize número de elementos de la página
     * @param orderBean orden del listado
     * @param filtros filtros del listado
     * @return listado paginado de expedientes de exclusión
     */
    public AtlasListAndCount<PropuestaResolucionDTO> obtenerDesistidoProvisional(final int index,
            final int pageSize, Object orderBean, Object filtros) {
        return this.obtenerResolucionProvisionalComite(index, pageSize,
                Arrays.asList(
                        Constantes.EstadoExpediente.PENDIENTE_PROPUESTA_RESOLUCION_DESESTIMADO_PROVISIONAL, // 257
                        Constantes.EstadoExpediente.PENDIENTE_PROPUESTA_RESOLUCION_RESERVA_PROVISIONAL,     // 258
                        Constantes.EstadoExpediente.PENDIENTE_PROPUESTA_RESOLUCION_SUSPENSO_PROVISIONAL     // 1990
                ));
    }

    
    /**
     * Abre el diálogo de subida de propuesta resolución provisional
     */
    public void subirPropuestaResolucionProvisionalDialog() {
        this.archivoResolucion = null;
        this.mostrarMensajeElegirFichero = Boolean.FALSE;
        PrimefacesUtils.mostrarPopupPF("dialogSubirPropuestaResolucionProvisional");
    }
    
    /**
     * Indica si se puede subir la resolución provisional basándose en si existen 
     * expedientes elegibles y si ninguno ha sido enviado ya a Portafirmas.
     *
     * @param esModoConsulta indica si la convocatoria está en modo consulta
     * @return true cuando el botón debe estar habilitado
     */
    public boolean habilitarBotonSubirResolucionProvisional(Boolean esModoConsulta) {
        if (this.idConvocatoria == null || Boolean.TRUE.equals(esModoConsulta)
                || Boolean.TRUE.equals(this.infoUsuarioBean.getRolGestorExterno())) {
            return false;
        }
        
        try {
            Integer idTramiteProv = this.utilConstantes.getGlobalCatalogosValores()
                    .get(Constantes.Tramite.RESOLUCION_CONVOCATORIA_PROVISIONAL);

            List<Integer> estadosComite = this.obtenerIdsEstadosComiteProvisional();

            List<PropuestaResolucionDTO> expedientes = this.expedienteDAO
                    .listaPropuestaResolucionComite(this.idConvocatoria, estadosComite);
            
            if (expedientes == null || expedientes.isEmpty()) {
                return false;
            }

            // REGLA NUEVA: Si algún expediente ya está en firmas, deshabilitamos la opción de volver a subir archivos
            for (PropuestaResolucionDTO elemento : expedientes) {
                if (this.documentoPtfrService.consultarDocumentoPortafirmaPorTramite(elemento.getIdExpediente(), idTramiteProv)) {
                    return false; 
                }
            }
            
            return true;
        } catch (Exception e) {
            log.error("Error al comprobar la habilitación del botón de resolución provisional", e);
            return false;
        }
    }


    /**
     * Recupera el documento provisional existente para un expediente concreto,
     * permitiendo localizarlo independientemente de su estado para poder reutilizar su ID.
     */
    private ExpedienteDocDTO getDocumentoResolucionProvisional(Integer idExpediente, Integer idTipoDocumento, Integer idTramite) {
        try {
            List<AtlasFilter> filtros = new ArrayList<>();
            filtros.add(new AtlasFilter(Constantes.Filtro.FILTRO_FCBAJA, Operador.NULL));
            filtros.add(new AtlasFilter(Constantes.Filtro.FILTRO_EXPEDIENTE_IDEXPEDIENTE, idExpediente, Operador.EQUALS));
            filtros.add(new AtlasFilter(Constantes.Filtro.FILTRO_COMPONENTE_TIPO_DOCUMENTO, idTipoDocumento, Operador.EQUALS));
            filtros.add(new AtlasFilter(Constantes.Filtro.FILTRO_TRAMITE, idTramite, Operador.EQUALS));
            
            List<AtlasSort> orden = new ArrayList<>();
            orden.add(new AtlasSort(Constantes.Filtro.FILTRO_FECHA_ALTA, false));
            
            List<ExpedienteDocDTO> documentos = this.expedienteDocService.buscar(0, 1, filtros, orden);
            return documentos.isEmpty() ? null : documentos.get(0);
        } catch (ServiceException e) {
            log.error("Error al buscar documento provisional previo para expediente: " + idExpediente, e);
            return null;
        }
    }
    
    /**
     * Sube a FICA el PDF de la propuesta de resolución provisional y lo guarda 
     * asociándolo a los expedientes pertinentes de la convocatoria.
     */
    public void cargarFicheroResolucionProvisional() {
        try {
            // 1. Recuperamos dinámicamente los ID reales mapeados en BBDD
            Integer idTramiteProv = this.utilConstantes.getGlobalCatalogosValores()
                    .get(Constantes.Tramite.RESOLUCION_CONVOCATORIA_PROVISIONAL);
            
            Integer idTipoDocProv = this.utilConstantes.getGlobalCatalogosValores()
                    .get(Constantes.TipoDocumento.PROPUESTA_RESOLUCION_PROVISIONAL);

            if (this.archivoResolucion != null && this.archivoResolucion.getFileName() != null 
                    && !this.archivoResolucion.getFileName().isEmpty()) {
                
                List<Integer> estadosComite = this.obtenerIdsEstadosComiteProvisional();

                List<PropuestaResolucionDTO> expedientes = this.expedienteDAO
                        .listaPropuestaResolucionComite(this.idConvocatoria, estadosComite);

                if (expedientes == null || expedientes.isEmpty()) {
                    AtlasMessageUtils.addErrorMessage("No hay expedientes elegibles en ninguna de las listas para asociar la resolución.");
                    return;
                }

                // Extraemos los bytes del archivo binario unificado
                byte[] contenido;
                try (InputStream entrada = this.archivoResolucion.getInputstream()) {
                    contenido = IOUtils.toByteArray(entrada);
                }

                // 3. SUBIDA FÍSICA ÚNICA A FICA (FUERA DEL BUCLE)
                ExpedienteDocDTO docFicaUnico = new ExpedienteDocDTO();
                docFicaUnico.setExpedienteDTO(this.expedienteService.buscarIdSimple(expedientes.get(0).getIdExpediente(), Boolean.FALSE));
                docFicaUnico.setTipoDocumentoDTO(this.catalogosValoresService.buscarId(idTipoDocProv));
                docFicaUnico.setTramiteDTO(this.catalogosValoresService.buscarId(idTramiteProv));
                docFicaUnico.setEstadoDTO(this.catalogosValoresService.buscarId(
                        this.utilConstantes.getGlobalCatalogosValores().get(Constantes.EstadoDocumento.REVISION_OK)));
                
                FicaMetadatos metadatosComunes = new FicaMetadatos();
                metadatosComunes.setNombreFichero(this.archivoResolucion.getFileName());
                metadatosComunes.setFechaFichero(new Date());
                metadatosComunes.setExtension(Constantes.Extensiones.PDF);
                metadatosComunes.setUsuario(UserUtils.getUserName().toUpperCase());
                metadatosComunes.setEncriptar(false);
                
                docFicaUnico.setFicaMetadatos(metadatosComunes);
                docFicaUnico.setContenidoFichero(contenido);

                docFicaUnico = this.expedienteDocService.subirDocumentoFica(docFicaUnico);
                Integer nuevoCdFica = docFicaUnico.getCdFica(); 

                int guardados = 0;

                // 4. Iteramos sobre el conjunto total de expedientes de las 3 tablas
                for (PropuestaResolucionDTO elemento : expedientes) {
                    Integer idExpediente = elemento.getIdExpediente();

                    // Buscamos si ya existía registro previo (para segundas subidas/sustitución)
                    ExpedienteDocDTO documento = this.getDocumentoResolucionProvisional(idExpediente, idTipoDocProv, idTramiteProv);
                    
                    boolean esSustitucion = (documento != null && documento.getIdExpedienteDoc() != null);
                    if (!esSustitucion) {
                        documento = new ExpedienteDocDTO();
                    }

                    documento.setExpedienteDTO(this.expedienteService.buscarIdSimple(idExpediente, Boolean.FALSE));
                    documento.setTipoDocumentoDTO(this.catalogosValoresService.buscarId(idTipoDocProv));
                    documento.setTramiteDTO(this.catalogosValoresService.buscarId(idTramiteProv));
                    documento.setEstadoDTO(this.catalogosValoresService.buscarId(
                            this.utilConstantes.getGlobalCatalogosValores().get(Constantes.EstadoDocumento.REVISION_OK)));
                    
                    documento.setFicaMetadatos(metadatosComunes);
                    documento.setCdFica(nuevoCdFica); // Vinculamos el FICA único compartido
                    documento.setContenidoFichero(contenido);

                    if (esSustitucion) {
                        this.ficaService.actualizarMetadatos(nuevoCdFica, metadatosComunes);
                    }

                    // Se realiza INSERT la primera vez y UPDATE en sustituciones sucesivas
                    this.expedienteDocService.guardarConHistorico(documento, UserUtils.getUserName().toUpperCase());
                    guardados++;
                }

                if (guardados > 0) {
                    AtlasMessageUtils.addInfoMessageFromBundle(ConstantesWeb.Mensajes.DOCUMENTO_MENSAJE_SUBIDA_OK);
                    this.mostrarMensajeElegirFichero = Boolean.FALSE;
                    this.archivoResolucion = null; 
                    this.cerrarSubirResolucionProvisionalDialog(); 
                } else {
                    AtlasMessageUtils.addErrorMessageFromBundle(ConstantesWeb.Mensajes.DOCUMENTO_MENSAJE_SUBIDA_KO);
                }

            } else {
                this.mostrarMensajeElegirFichero = Boolean.TRUE;
                PrimefacesUtils.mostrarPopupPF("dialogSubirPropuestaResolucionProvisional");
            }
        } catch (Exception e) {
            AtlasMessageUtils.addErrorMessageFromBundle(ConstantesWeb.Mensajes.DOCUMENTO_MENSAJE_SUBIDA_KO);
            log.error("Error al procesar la carga integral de resolución provisional: " + e.getMessage(), e);
        }
    }





    
    /**
     * Comprueba si existe al menos un documento de resolución provisional subido a FICA
     * asociado a los expedientes activos de la pestaña para habilitar el botón de descarga.
     *
     * @return true si el botón de descarga debe estar activo
     */
    public Boolean habilitarDescargarPropuestaProv() {
        if (this.idConvocatoria == null || Boolean.TRUE.equals(this.infoUsuarioBean.getRolGestorExterno())) {
            return Boolean.FALSE;
        }

        try {
            Integer idTramiteProv = this.utilConstantes.getGlobalCatalogosValores().get(Constantes.Tramite.RESOLUCION_CONVOCATORIA_PROVISIONAL);
            Integer idTipoDocProv = this.utilConstantes.getGlobalCatalogosValores().get(Constantes.TipoDocumento.PROPUESTA_RESOLUCION_PROVISIONAL);

            List<Integer> estadosComite = this.obtenerIdsEstadosComiteProvisional();

            List<PropuestaResolucionDTO> expedientes = this.expedienteDAO
                    .listaPropuestaResolucionComite(this.idConvocatoria, estadosComite);

            if (expedientes == null || expedientes.isEmpty()) {
                return Boolean.FALSE;
            }

            for (PropuestaResolucionDTO elemento : expedientes) {
                ExpedienteDocDTO documento = this.getDocumentoResolucionProvisional(elemento.getIdExpediente(), idTipoDocProv, idTramiteProv);
                if (documento != null && documento.getCdFica() != null) {
                    return Boolean.TRUE;
                }
            }
        } catch (Exception e) {
            log.error("Error en habilitarDescargarPropuestaProv", e);
        }

        return Boolean.FALSE;
    }

    /**
     * Recupera la resolución provisional común desde FICA tomando como referencia 
     * el primer expediente activo de la subpestaña que disponga del identificador.
     */
    public void descargarFicheroProvisional() {
        try {
            Integer idTramiteProv = this.utilConstantes.getGlobalCatalogosValores()
                    .get(Constantes.Tramite.RESOLUCION_CONVOCATORIA_PROVISIONAL);
            Integer idTipoDocProv = this.utilConstantes.getGlobalCatalogosValores()
                    .get(Constantes.TipoDocumento.PROPUESTA_RESOLUCION_PROVISIONAL);

            List<Integer> estadosComite = this.obtenerIdsEstadosComiteProvisional();

            List<PropuestaResolucionDTO> expedientes = this.expedienteDAO
                    .listaPropuestaResolucionComite(this.idConvocatoria, estadosComite);
            
            Integer cdFicaDescarga = null;
            
            // Localizamos el primer registro que ya contenga el CD_FICA común
            if (expedientes != null && !expedientes.isEmpty()) {
                for (PropuestaResolucionDTO elemento : expedientes) {
                    ExpedienteDocDTO documento = this.getDocumentoResolucionProvisional(elemento.getIdExpediente(), idTipoDocProv, idTramiteProv);
                    if (documento != null && documento.getCdFica() != null) {
                        cdFicaDescarga = documento.getCdFica();
                        break;
                    }
                }
            }

            if (cdFicaDescarga != null) {
                // Recuperamos el archivo físico desde el repositorio documental
                FicaFichero ficaFichero = this.ficaService.recuperar(cdFicaDescarga);
                
                // Forzamos la descarga del flujo binario en el navegador del usuario
                UtilesWeb.openFile(ficaFichero.getDatosFichero(), ficaFichero.getExtension(),
                        FilenameUtils.removeExtension(ficaFichero.getNombreFichero()));
            } else {
                AtlasMessageUtils.addErrorMessageFromBundle(ConstantesWeb.Mensajes.DOCUMENTO_MENSAJE_DESCARGAR_KO);
            }
        } catch (ServiceException e) {
            AtlasMessageUtils.addErrorMessageFromBundle(ConstantesWeb.Mensajes.DOCUMENTO_MENSAJE_DESCARGAR_KO);
            log.error("Error al descargar la propuesta de resolución provisional: " + e.getMessage(), e);
        }
    }
    
    /**
     * Encola en el Portafirmas corporativo la propuesta de resolución provisional
     * para todos los expedientes de la subpestaña, agrupando las peticiones creadas.
     */
    /**
     * Encola en el Portafirmas la propuesta de resolución provisional.
     * El primer expediente insertado se establece con id_doc_ptfr_padre = 0,
     * y los siguientes registros guardan el ID del primero en dicha columna.
     */
    public void enviarPropuestaProvPortafirmas() {
        try {
            // Recuperamos el idConvocatoria desde convocatoriasBean si se perdió en la petición request
            if (this.idConvocatoria == null && this.convocatoriasBean != null 
                    && this.convocatoriasBean.getConvocatoriaDTO() != null) {
                this.idConvocatoria = this.convocatoriasBean.getConvocatoriaDTO().getIdConvocatoria();
            }

            if (this.convocatoriaDTO == null && this.idConvocatoria != null) {
                this.convocatoriaDTO = this.convocatoriaService.buscarId(this.idConvocatoria);
            }


            Integer idTramiteProv = this.utilConstantes.getGlobalCatalogosValores()
                    .get(Constantes.Tramite.RESOLUCION_CONVOCATORIA_PROVISIONAL);
            Integer idTipoDocProv = this.utilConstantes.getGlobalCatalogosValores()
                    .get(Constantes.TipoDocumento.PROPUESTA_RESOLUCION_PROVISIONAL);

            List<Integer> estadosComite = this.obtenerIdsEstadosComiteProvisional();

            List<PropuestaResolucionDTO> expedientes = this.expedienteDAO
                    .listaPropuestaResolucionComite(this.idConvocatoria, estadosComite);
            
            // 0. PRE-VALIDACIÓN: Comprobamos que todos los expedientes que requieren impreso de aceptación
            // tengan su impreso correctamente configurado ANTES de encolar ningún envío en Portafirmas
            if (Boolean.TRUE.equals(this.convocatoriaDTO.getItAceptaProv())) {
                Integer idPendConcedido = this.utilConstantes.getGlobalCatalogosValores()
                        .get(Constantes.EstadoExpediente.PENDIENTE_PROPUESTA_RESOLUCION_CONCEDIDO_PROVISIONAL); // 256
                List<Integer> tipoImpresoAceptacion = Collections.singletonList(
                        this.utilConstantes.getGlobalCatalogosValores()
                                .get(Constantes.TipoImpreso.FORMULARIO_ACEPTACION_AYUDA));

                for (PropuestaResolucionDTO elemento : expedientes) {
                    ExpedienteDTO expCheck = this.expedienteService
                            .buscarIdSimple(elemento.getIdExpediente(), Boolean.FALSE);
                    if (expCheck != null && expCheck.getEstadoComiteDTO() != null
                            && Objects.equals(idPendConcedido, expCheck.getEstadoComiteDTO().getIdValor())
                            && expCheck.getConvocatoriaActDTO() != null) {
                        ImpresoDTO impresoAcept = this.impresoService.buscarPorConvActor(
                                this.idConvocatoria,
                                expCheck.getConvocatoriaActDTO().getIdActor(),
                                tipoImpresoAceptacion);
                        this.expedienteService.validarEstructuraImpreso(impresoAcept);
                    }
                }
            }

            int insertados = 0;
            Integer idDocPtfrPadre = null;
            boolean error = false;
            String mensajeErrorEspecifico = null;

            for (PropuestaResolucionDTO elemento : expedientes) {
                Integer idExpediente = elemento.getIdExpediente();
                try {
                    if (Boolean.TRUE.equals(this.documentoPtfrService.consultarDocumentoPortafirmaPorTramite(idExpediente, idTramiteProv))) {
                        continue;
                    }

                    ExpedienteDocDTO documento = this.getDocumentoResolucionProvisional(idExpediente, idTipoDocProv, idTramiteProv);
                    if (documento == null || documento.getCdFica() == null) {
                        error = true;
                        continue;
                    }

                    // 1. PRIMERO: Validamos/creamos el impreso de aceptación y preparamos el cambio de estado
                    // (si el impreso no tiene bloques o el bloque de documentos está vacío, lanza ServiceException ANTES de encolar en PTFR)
                    ExpedienteDTO expActualizar = this.expedienteService.buscarIdSimple(idExpediente, Boolean.TRUE);
                    CatalogosValoresDTO nuevoEstadoDTO = null;

                    if (expActualizar != null && expActualizar.getEstadoComiteDTO() != null) {
                        Integer idEstadoComiteActual = expActualizar.getEstadoComiteDTO().getIdValor();

                        Integer idPendConcedido = this.utilConstantes.getGlobalCatalogosValores()
                                .get(Constantes.EstadoExpediente.PENDIENTE_PROPUESTA_RESOLUCION_CONCEDIDO_PROVISIONAL); // 256
                        Integer idPendDesestimado = this.utilConstantes.getGlobalCatalogosValores()
                                .get(Constantes.EstadoExpediente.PENDIENTE_PROPUESTA_RESOLUCION_DESESTIMADO_PROVISIONAL); // 257
                        Integer idPendReserva = this.utilConstantes.getGlobalCatalogosValores()
                                .get(Constantes.EstadoExpediente.PENDIENTE_PROPUESTA_RESOLUCION_RESERVA_PROVISIONAL); // 258
                        Integer idPendSuspenso = this.utilConstantes.getGlobalCatalogosValores()
                                .get(Constantes.EstadoExpediente.PENDIENTE_PROPUESTA_RESOLUCION_SUSPENSO_PROVISIONAL); // 1990

                        Integer constanteNuevoEstado = null;
                        if (Objects.equals(idPendConcedido, idEstadoComiteActual)) {
                            constanteNuevoEstado = Constantes.EstadoExpediente.APROBADO_PROVISIONAL; // 219

                            if (Boolean.TRUE.equals(this.convocatoriaDTO.getItAceptaProv())) {
                                ConvocatoriaActDTO convocatoriaActDTO = this.convocatoriaActService
                                        .buscarId(expActualizar.getConvocatoriaActDTO().getIdActor());
                                SolicitudDTO solicitudDTO = this.solicitudService
                                        .buscarPorExpediente(expActualizar.getIdExpediente());
                                if (convocatoriaActDTO != null) {
                                    this.expedienteService.crearImpresosAceptacionExpdteProv(
                                            solicitudDTO, convocatoriaActDTO, expActualizar);
                                }
                            }
                        } else if (Objects.equals(idPendDesestimado, idEstadoComiteActual)
                                || Objects.equals(idPendReserva, idEstadoComiteActual)
                                || Objects.equals(idPendSuspenso, idEstadoComiteActual)) {
                            constanteNuevoEstado = Constantes.EstadoExpediente.DENEGADO_PROVISIONAL; // 218
                        }

                        if (constanteNuevoEstado != null) {
                            Integer idNuevoEstado = this.utilConstantes.getGlobalCatalogosValores().get(constanteNuevoEstado);
                            nuevoEstadoDTO = this.catalogosValoresService.buscarId(idNuevoEstado);
                        }
                    }

                    // 2. SEGUNDO: Encolamos en Portafirmas una vez validado el impreso
                    FicaFichero fichero = this.ficaService.recuperar(documento.getCdFica());
                    Boolean insertadoCorrectamente = this.documentoPtfrService.guardarEnvioEnDcoumentoPTFR(
                            this.convocatoriaDTO,
                            this.expedienteService.buscarIdSimple(idExpediente, Boolean.FALSE),
                            idExpediente,
                            idTramiteProv,
                            fichero.getDatosFichero(),
                            null, null, null
                    );

                    if (Boolean.TRUE.equals(insertadoCorrectamente)) {
                        List<AtlasFilter> filtrosPtfr = new ArrayList<>();
                        filtrosPtfr.add(new AtlasFilter(Constantes.Filtro.FILTRO_FCBAJA, Operador.NULL));
                        filtrosPtfr.add(new AtlasFilter("idExpediente", idExpediente, Operador.EQUALS));
                        filtrosPtfr.add(new AtlasFilter("tramite.idValor", idTramiteProv, Operador.EQUALS));

                        List<AtlasSort> ordenPtfr = new ArrayList<>();
                        ordenPtfr.add(new AtlasSort("idDocumentoPtfr", false));

                        List<DocumentoPtfrDTO> listaPtfr = this.documentoPtfrService.buscar(0, 1, filtrosPtfr, ordenPtfr);
                        if (listaPtfr != null && !listaPtfr.isEmpty()) {
                            DocumentoPtfrDTO registroCreado = listaPtfr.get(0);
                            if (idDocPtfrPadre == null) {
                                idDocPtfrPadre = registroCreado.getIdDocumentoPtfr();
                                registroCreado.setIdDocPtfrPadre(0);
                                this.documentoPtfrService.guardar(registroCreado);
                            } else {
                                registroCreado.setIdDocPtfrPadre(idDocPtfrPadre);
                                this.documentoPtfrService.guardar(registroCreado);
                            }
                            documento.setIdDocumentoPtfr(registroCreado.getIdDocumentoPtfr());
                        }

                        documento.setEstadoDTO(this.catalogosValoresService.buscarId(
                                this.utilConstantes.getGlobalCatalogosValores().get(Constantes.EstadoDocumento.ENVIO_COLA_NOTIFICACIONES)));
                        this.expedienteDocService.guardarConHistorico(documento, UserUtils.getUserName().toUpperCase());

                        if (nuevoEstadoDTO != null) {
                            expActualizar = this.expedienteService.buscarIdSimple(idExpediente, Boolean.FALSE);
                            expActualizar.setEstadoDTO(nuevoEstadoDTO);
                            expActualizar.setEstadoProvisionalDTO(nuevoEstadoDTO);
                            this.expedienteService.guardar(expActualizar);
                        }

                        insertados++;
                    }

                } catch (ServiceException e) {
                    log.error("Error al enviar a portafirmas el expediente " + idExpediente, e);
                    error = true;
                    if (StringUtils.isNotBlank(e.getMessage())) {
                        mensajeErrorEspecifico = e.getMessage();
                    }
                }
            }

            if (insertados > 0 && !error) {
                AtlasMessageUtils.addInfoMessageFromBundle(ConstantesWeb.Mensajes.ENVIO_COLA_PORTAFIRMAS_CORRECTO);
            } else if (error) {
                if (mensajeErrorEspecifico != null) {
                    AtlasMessageUtils.addErrorMessage(mensajeErrorEspecifico);
                } else {
                    AtlasMessageUtils.addErrorMessageFromBundle(ConstantesWeb.Err.ERROR_ENVIAR_PORTAFIRMA);
                }
            }

        } catch (Exception e) {
            log.error("Error general en el envío en bloque a Portafirmas corporativo", e);
            if (e.getMessage() != null && !e.getMessage().trim().isEmpty()) {
                AtlasMessageUtils.addErrorMessage(e.getMessage());
            } else {
                AtlasMessageUtils.addErrorMessageFromBundle(ConstantesWeb.Err.ERROR_ENVIAR_PORTAFIRMA);
            }
        }
    }

    /**
     * Comprueba de forma independiente si ya existen registros en saii_documento_ptfr 
     * para los expedientes de la subpestaña con el fin de forzar el deshabilitado del botón.
     *
     * @return true si ya hay envíos realizados y el botón debe deshabilitarse
     */
    public boolean bloquearBotonPorEnvioExistentePtfr() {
        if (this.idConvocatoria == null) {
            return true; // Si no hay convocatoria, se bloquea por seguridad
        }

        try {
            Integer idTramiteProv = this.utilConstantes.getGlobalCatalogosValores()
                    .get(Constantes.Tramite.RESOLUCION_CONVOCATORIA_PROVISIONAL);

            List<Integer> estadosComite = this.obtenerIdsEstadosComiteProvisional();

            List<PropuestaResolucionDTO> expedientes = this.expedienteDAO
                    .listaPropuestaResolucionComite(this.idConvocatoria, estadosComite);

            if (expedientes == null || expedientes.isEmpty()) {
                return true; // Si no hay expedientes en pantalla, el botón no debe pulsarse
            }

            // Si detectamos que tan solo un expediente ya fue enviado a portafirmas, devolvemos true para deshabilitar
            for (PropuestaResolucionDTO elemento : expedientes) {
                // Si tu arquitectura maneja EntityManager de JPA directo, un this.documentoPtfrService.refresh() o limpiar caché evita lecturas sucias
                if (Boolean.TRUE.equals(this.documentoPtfrService.consultarDocumentoPortafirmaPorTramite(elemento.getIdExpediente(), idTramiteProv))) {
                    return true; 
                }
            }
        } catch (Exception e) {
            log.error("Error en la comprobación independiente de bloqueo del botón Portafirmas", e);
            return true;
        }

        return false; // No hay ningún envío previo, se puede habilitar si cumple el resto de condiciones
    }

    
    public void subirPropuestaResolucionDefinitivaDialog() {
        this.mostrarMensajeElegirFicheroPropDef = false;
        this.archivoPropuestaDefinitiva = null;
        PrimefacesUtils.mostrarPopupPF("dialogSubirPropuestaResolucionDefinitiva");
    }

    public void cerrarSubirPropuestaDefinitivaDialog() {
        this.mostrarMensajeElegirFicheroPropDef = false;
        this.archivoPropuestaDefinitiva = null;
        PrimefacesUtils.ocultarPopupPF("dialogSubirPropuestaResolucionDefinitiva");
    }

    // =========================================================================
    // 1. CARGA DE LAS DOS LISTAS DE LA SUBPESTAÑA (253 Y 254)
    // =========================================================================
    public AtlasListAndCount<PropuestaResolucionDTO> obtenerConcedidoDefinitivo(final int index,
            final int pageSize, Object orderBean, Object filtros) {
        return this.obtenerResolucionConcedidoProvisional(index, pageSize,
                Arrays.asList(Constantes.EstadoExpediente.PENDIENTE_PROPUESTA_RESOLUCION_CONCEDIDO_DEFINITIVO, // 260
                        Constantes.EstadoExpediente.PROPUESTA_RESOLUCION_CONCEDIDO_DEFINITIVO, // 253
                        Constantes.EstadoExpediente.PENDIENTE_PROPUESTA_RESOLUCION_CONCESION_CONCEDIDO_DEFINITIVO // 262
                ));
    }

    public AtlasListAndCount<PropuestaResolucionDTO> obtenerDenegadoDefinitivo(final int index,
            final int pageSize, Object orderBean, Object filtros) {
        return this.obtenerResolucionConcedidoProvisional(index, pageSize,
                Arrays.asList(Constantes.EstadoExpediente.PENDIENTE_PROPUESTA_RESOLUCION_DENEGADO_DEFINITIVO, // 261
                        Constantes.EstadoExpediente.PROPUESTA_RESOLUCION_DENEGADO_DEFINITIVO, // 254
                        Constantes.EstadoExpediente.PENDIENTE_PROPUESTA_RESOLUCION_CONCESION_DENEGADO_DEFINITIVO // 263
                ));
    }

    // =========================================================================
    // 2. SUBIDA Y REEMPLAZO DE FICA UNIFICADO (TRÁMITE 1918)
    // =========================================================================
    public void cargarFicheroPropuestaDefinitiva() {
        try {
            // Trámite 1918 = Resolución Convocatoria Definitiva
            Integer idTramiteDef = this.utilConstantes.getGlobalCatalogosValores()
                    .get(Constantes.Tramite.RESOLUCION_CONVOCATORIA_DEFINITIVO);
            // Ajusta la constante del tipo de documento correspondiente a
            // Propuesta Resolución Definitiva
            Integer idTipoDocDef = this.utilConstantes.getGlobalCatalogosValores()
                    .get(Constantes.TipoDocumento.PROPUESTA_RESOLUCION_DEFINITIVA);

            if (this.archivoPropuestaDefinitiva != null
                    && this.archivoPropuestaDefinitiva.getFileName() != null
                    && !this.archivoPropuestaDefinitiva.getFileName().isEmpty()) {

                List<Integer> estadosPendientes = Arrays.asList(
                        this.utilConstantes.getGlobalCatalogosValores().get(
                                Constantes.EstadoExpediente.PENDIENTE_PROPUESTA_RESOLUCION_CONCEDIDO_DEFINITIVO), // 260
                        this.utilConstantes.getGlobalCatalogosValores().get(
                                Constantes.EstadoExpediente.PENDIENTE_PROPUESTA_RESOLUCION_DENEGADO_DEFINITIVO) // 261
                );

                List<PropuestaResolucionDTO> expedientes = this.expedienteDAO
                        .listaPropuestaResolucion(this.idConvocatoria, estadosPendientes);

                if (expedientes == null || expedientes.isEmpty()) {
                    AtlasMessageUtils.addErrorMessage(
                            "No hay expedientes elegibles para asociar esta propuesta definitiva.");
                    return;
                }

                byte[] contenido;
                try (InputStream entrada = this.archivoPropuestaDefinitiva.getInputstream()) {
                    contenido = IOUtils.toByteArray(entrada);
                }

                // Subida física única a FICA fuera del bucle
                ExpedienteDocDTO docFicaUnico = new ExpedienteDocDTO();
                docFicaUnico.setExpedienteDTO(this.expedienteService
                        .buscarIdSimple(expedientes.get(0).getIdExpediente(), Boolean.FALSE));
                docFicaUnico
                        .setTipoDocumentoDTO(this.catalogosValoresService.buscarId(idTipoDocDef));
                docFicaUnico.setTramiteDTO(this.catalogosValoresService.buscarId(idTramiteDef));
                docFicaUnico.setEstadoDTO(this.catalogosValoresService.buscarId(this.utilConstantes
                        .getGlobalCatalogosValores().get(Constantes.EstadoDocumento.REVISION_OK)));

                FicaMetadatos metadatosComunes = new FicaMetadatos();
                metadatosComunes.setNombreFichero(this.archivoPropuestaDefinitiva.getFileName());
                metadatosComunes.setFechaFichero(new Date());
                metadatosComunes.setExtension(Constantes.Extensiones.PDF);
                metadatosComunes.setUsuario(UserUtils.getUserName().toUpperCase());
                metadatosComunes.setEncriptar(false);

                docFicaUnico.setFicaMetadatos(metadatosComunes);
                docFicaUnico.setContenidoFichero(contenido);

                docFicaUnico = this.expedienteDocService.subirDocumentoFica(docFicaUnico);
                Integer nuevoCdFica = docFicaUnico.getCdFica();

                int guardados = 0;

                for (PropuestaResolucionDTO elemento : expedientes) {
                    Integer idExpediente = elemento.getIdExpediente();

                    // Reutilizamos tu buscador genérico por expediente, tipoDoc
                    // y trámite
                    ExpedienteDocDTO documento = this.getDocumentoResolucionProvisional(
                            idExpediente, idTipoDocDef, idTramiteDef);

                    boolean esSustitucion = (documento != null
                            && documento.getIdExpedienteDoc() != null);
                    if (!esSustitucion) {
                        documento = new ExpedienteDocDTO();
                    }

                    documento.setExpedienteDTO(
                            this.expedienteService.buscarIdSimple(idExpediente, Boolean.FALSE));
                    documento.setTipoDocumentoDTO(
                            this.catalogosValoresService.buscarId(idTipoDocDef));
                    documento.setTramiteDTO(this.catalogosValoresService.buscarId(idTramiteDef));
                    documento.setEstadoDTO(this.catalogosValoresService
                            .buscarId(this.utilConstantes.getGlobalCatalogosValores()
                                    .get(Constantes.EstadoDocumento.REVISION_OK)));

                    documento.setFicaMetadatos(metadatosComunes);
                    documento.setCdFica(nuevoCdFica);
                    documento.setContenidoFichero(contenido);

                    if (esSustitucion) {
                        this.ficaService.actualizarMetadatos(nuevoCdFica, metadatosComunes);
                    }

                    this.expedienteDocService.guardarConHistorico(documento,
                            UserUtils.getUserName().toUpperCase());
                    guardados++;
                }

                if (guardados > 0) {
                    AtlasMessageUtils.addInfoMessageFromBundle(
                            ConstantesWeb.Mensajes.DOCUMENTO_MENSAJE_SUBIDA_OK);
                    this.mostrarMensajeElegirFicheroPropDef = false;
                    this.archivoPropuestaDefinitiva = null;
                    this.cerrarSubirResolucionDefinitivaDialog();
                } else {
                    AtlasMessageUtils.addErrorMessageFromBundle(
                            ConstantesWeb.Mensajes.DOCUMENTO_MENSAJE_SUBIDA_KO);
                }
            } else {
                this.mostrarMensajeElegirFicheroPropDef = true;
                PrimefacesUtils.mostrarPopupPF("dialogSubirPropuestaResolucionDefinitiva");
            }
        } catch (Exception e) {
            AtlasMessageUtils
                    .addErrorMessageFromBundle(ConstantesWeb.Mensajes.DOCUMENTO_MENSAJE_SUBIDA_KO);
            log.error("Error al subir la propuesta de resolución definitiva: " + e.getMessage(), e);
        }
    }

    // =========================================================================
    // 3. DESCARGA DEL DOCUMENTO DEFINITIVO
    // =========================================================================
    public void descargarFicheroPropuestaDefinitiva() {
        try {
            Integer idTramiteDef = this.utilConstantes.getGlobalCatalogosValores()
                    .get(Constantes.Tramite.RESOLUCION_CONVOCATORIA_DEFINITIVO); // 1918
            Integer idTipoDocDef = this.utilConstantes.getGlobalCatalogosValores()
                    .get(Constantes.TipoDocumento.PROPUESTA_RESOLUCION_DEFINITIVA); // 303

            List<Integer> estadosVisibles = Arrays.asList(
                    this.utilConstantes.getGlobalCatalogosValores().get(
                            Constantes.EstadoExpediente.PROPUESTA_RESOLUCION_CONCEDIDO_DEFINITIVO), // 253
                    this.utilConstantes.getGlobalCatalogosValores().get(
                            Constantes.EstadoExpediente.PROPUESTA_RESOLUCION_DENEGADO_DEFINITIVO), // 254
                    this.utilConstantes.getGlobalCatalogosValores()
                            .get(Constantes.EstadoExpediente.CONCEDIDO_DEFINITIVO_ANTES_ACEPTADO), // 246
                    this.utilConstantes.getGlobalCatalogosValores().get(
                            Constantes.EstadoExpediente.PENDIENTE_PROPUESTA_RESOLUCION_CONCEDIDO_DEFINITIVO), // 260
                    this.utilConstantes.getGlobalCatalogosValores().get(
                            Constantes.EstadoExpediente.PENDIENTE_PROPUESTA_RESOLUCION_DENEGADO_DEFINITIVO), // 261        
                    this.utilConstantes.getGlobalCatalogosValores()
                            .get(Constantes.EstadoExpediente.DENEGADO_DEFINITIVO));

            List<PropuestaResolucionDTO> expedientes = this.expedienteDAO
                    .listaPropuestaResolucion(this.idConvocatoria, estadosVisibles);
            Integer cdFicaDescarga = null;

            if (expedientes != null && !expedientes.isEmpty()) {
                for (PropuestaResolucionDTO elemento : expedientes) {
                    ExpedienteDocDTO documento = this.getDocumentoResolucionProvisional(
                            elemento.getIdExpediente(), idTipoDocDef, idTramiteDef);
                    if (documento != null && documento.getCdFica() != null) {
                        cdFicaDescarga = documento.getCdFica();
                        break;
                    }
                }
            }

            if (cdFicaDescarga != null) {
                FicaFichero ficaFichero = this.ficaService.recuperar(cdFicaDescarga);
                UtilesWeb.openFile(ficaFichero.getDatosFichero(), ficaFichero.getExtension(),
                        FilenameUtils.removeExtension(ficaFichero.getNombreFichero()));
            } else {
                AtlasMessageUtils.addErrorMessageFromBundle(
                        ConstantesWeb.Mensajes.DOCUMENTO_MENSAJE_DESCARGAR_KO);
            }
        } catch (ServiceException e) {
            AtlasMessageUtils.addErrorMessageFromBundle(
                    ConstantesWeb.Mensajes.DOCUMENTO_MENSAJE_DESCARGAR_KO);
            log.error("Error al descargar la propuesta definitiva: " + e.getMessage(), e);
        }
    }

    // =========================================================================
    // 4. ENVÍO A PORTAFIRMAS Y ACTUALIZACIÓN A ESTADO 246
    // =========================================================================
    // =========================================================================
    // 4. ENVÍO A PORTAFIRMAS Y ACTUALIZACIÓN DE ESTADOS DEFINITIVOS
    // =========================================================================
    public void enviarPropuestaDefPortafirmas(Integer idConvocatoriaParam) {
        try {
            if (this.idConvocatoria == null && idConvocatoriaParam != null) {
                this.idConvocatoria = idConvocatoriaParam;
            }
            if (this.convocatoriaDTO == null) {
                this.convocatoriaDTO = this.convocatoriaService.buscarId(this.idConvocatoria);
            }
            Integer idTramiteDef = this.utilConstantes.getGlobalCatalogosValores()
                    .get(Constantes.Tramite.RESOLUCION_CONVOCATORIA_DEFINITIVO); // 1918
            Integer idTipoDocDef = this.utilConstantes.getGlobalCatalogosValores()
                    .get(Constantes.TipoDocumento.PROPUESTA_RESOLUCION_DEFINITIVA);
            List<Integer> estadosPendientes = Arrays.asList(
                    this.utilConstantes.getGlobalCatalogosValores().get(
                            Constantes.EstadoExpediente.PENDIENTE_PROPUESTA_RESOLUCION_CONCEDIDO_DEFINITIVO), // 260
                    this.utilConstantes.getGlobalCatalogosValores().get(
                            Constantes.EstadoExpediente.PENDIENTE_PROPUESTA_RESOLUCION_DENEGADO_DEFINITIVO)); // 261
            List<PropuestaResolucionDTO> expedientes = this.expedienteDAO
                    .listaPropuestaResolucion(this.idConvocatoria, estadosPendientes);

            // 0. PRE-VALIDACIÓN: Comprobamos que todos los expedientes que requieren impreso de aceptación
            // tengan su impreso correctamente configurado ANTES de encolar ningún envío en Portafirmas
            if (Boolean.FALSE.equals(this.convocatoriaDTO.getItAceptaProv())
                    || this.convocatoriaDTO.getItAceptaProv() == null) {
                Integer idPropConcedidoDef = this.utilConstantes.getGlobalCatalogosValores()
                        .get(Constantes.EstadoExpediente.PENDIENTE_PROPUESTA_RESOLUCION_CONCEDIDO_DEFINITIVO); // 260
                List<Integer> tipoImpresoAceptacion = Collections.singletonList(
                        this.utilConstantes.getGlobalCatalogosValores()
                                .get(Constantes.TipoImpreso.FORMULARIO_ACEPTACION_AYUDA));

                for (PropuestaResolucionDTO elemento : expedientes) {
                    ExpedienteDTO expCheck = this.expedienteService
                            .buscarIdSimple(elemento.getIdExpediente(), Boolean.FALSE);
                    if (expCheck != null && expCheck.getEstadoDTO() != null
                            && Objects.equals(idPropConcedidoDef, expCheck.getEstadoDTO().getIdValor())
                            && expCheck.getConvocatoriaActDTO() != null) {
                        ImpresoDTO impresoAcept = this.impresoService.buscarPorConvActor(
                                this.idConvocatoria,
                                expCheck.getConvocatoriaActDTO().getIdActor(),
                                tipoImpresoAceptacion);
                        this.expedienteService.validarEstructuraImpreso(impresoAcept);
                    }
                }
            }
            
            int insertados = 0;
            Integer idDocPtfrPadre = null;
            boolean error = false;
            String mensajeErrorEspecifico = null;

            for (PropuestaResolucionDTO elemento : expedientes) {
                Integer idExpediente = elemento.getIdExpediente();
                try {
                    if (Boolean.TRUE.equals(this.documentoPtfrService
                            .consultarDocumentoPortafirmaPorTramite(idExpediente, idTramiteDef))) {
                        continue;
                    }
                    ExpedienteDocDTO documento = this.getDocumentoResolucionProvisional(
                            idExpediente, idTipoDocDef, idTramiteDef);
                    if (documento == null || documento.getCdFica() == null) {
                        error = true;
                        continue;
                    }

                    // 1. PRIMERO: Validamos/creamos el impreso de aceptación y preparamos el cambio de estado
                    // (si el impreso no tiene bloques o el bloque de documentos está vacío, lanza ServiceException ANTES de encolar en PTFR)
                    ExpedienteDTO expActualizar = this.expedienteService
                            .buscarIdSimple(idExpediente, Boolean.TRUE);
                    CatalogosValoresDTO nuevoEstadoDTO = null;

                    if (expActualizar != null && expActualizar.getEstadoDTO() != null) {
                        Integer idEstadoActual = expActualizar.getEstadoDTO().getIdValor();
                        Integer idPropConcedidoDef = this.utilConstantes
                                .getGlobalCatalogosValores()
                                .get(Constantes.EstadoExpediente.PENDIENTE_PROPUESTA_RESOLUCION_CONCEDIDO_DEFINITIVO); // 260
                        Integer idPropDenegadoDef = this.utilConstantes
                                .getGlobalCatalogosValores()
                                .get(Constantes.EstadoExpediente.PENDIENTE_PROPUESTA_RESOLUCION_DENEGADO_DEFINITIVO); // 261
                        Integer idNuevoEstado = null;

                        if (idPropConcedidoDef != null
                                && idPropConcedidoDef.equals(idEstadoActual)) {
                            idNuevoEstado = this.utilConstantes.getGlobalCatalogosValores()
                                    .get(Constantes.EstadoExpediente.PROPUESTA_RESOLUCION_CONCEDIDO_DEFINITIVO); // 253

                            // Creamos/validamos el impreso sólo si pasa al estado 253 y el IT_ACEPTA_PROV = N
                            if (Boolean.FALSE.equals(this.convocatoriaDTO.getItAceptaProv())
                                    || this.convocatoriaDTO.getItAceptaProv() == null) {
                                ConvocatoriaActDTO convocatoriaActDTO = this.convocatoriaActService
                                        .buscarId(expActualizar.getConvocatoriaActDTO().getIdActor());
                                SolicitudDTO solicitudDTO = this.solicitudService
                                        .buscarPorExpediente(expActualizar.getIdExpediente());
                                if (convocatoriaActDTO != null) {
                                    this.expedienteService.crearImpresosAceptacionExpdteDef(
                                            solicitudDTO, convocatoriaActDTO, expActualizar);
                                }
                            }
                        } else if (idPropDenegadoDef != null
                                && idPropDenegadoDef.equals(idEstadoActual)) {
                            idNuevoEstado = this.utilConstantes.getGlobalCatalogosValores()
                                    .get(Constantes.EstadoExpediente.PROPUESTA_RESOLUCION_DENEGADO_DEFINITIVO); // 254
                        }

                        if (idNuevoEstado != null) {
                            nuevoEstadoDTO = this.catalogosValoresService.buscarId(idNuevoEstado);
                        }
                    }

                    // 2. SEGUNDO: Encolamos en Portafirmas una vez validado el impreso
                    FicaFichero fichero = this.ficaService.recuperar(documento.getCdFica());
                    Boolean insertadoCorrectamente = this.documentoPtfrService
                            .guardarEnvioEnDcoumentoPTFR(this.convocatoriaDTO,
                                    this.expedienteService.buscarIdSimple(idExpediente,
                                            Boolean.FALSE),
                                    idExpediente, idTramiteDef, fichero.getDatosFichero(), null,
                                    null, null);

                    if (Boolean.TRUE.equals(insertadoCorrectamente)) {
                        List<AtlasFilter> filtrosPtfr = new ArrayList<>();
                        filtrosPtfr.add(
                                new AtlasFilter(Constantes.Filtro.FILTRO_FCBAJA, Operador.NULL));
                        filtrosPtfr.add(
                                new AtlasFilter("idExpediente", idExpediente, Operador.EQUALS));
                        filtrosPtfr.add(
                                new AtlasFilter("tramite.idValor", idTramiteDef, Operador.EQUALS));

                        List<AtlasSort> ordenPtfr = new ArrayList<>();
                        ordenPtfr.add(new AtlasSort("idDocumentoPtfr", false));

                        List<DocumentoPtfrDTO> listaPtfr = this.documentoPtfrService.buscar(0, 1,
                                filtrosPtfr, ordenPtfr);

                        if (listaPtfr != null && !listaPtfr.isEmpty()) {
                            DocumentoPtfrDTO registroCreado = listaPtfr.get(0);
                            if (idDocPtfrPadre == null) {
                                idDocPtfrPadre = registroCreado.getIdDocumentoPtfr();
                                registroCreado.setIdDocPtfrPadre(0);
                                this.documentoPtfrService.guardar(registroCreado);
                            } else {
                                registroCreado.setIdDocPtfrPadre(idDocPtfrPadre);
                                this.documentoPtfrService.guardar(registroCreado);
                            }
                            documento.setIdDocumentoPtfr(registroCreado.getIdDocumentoPtfr());
                        }
                        documento.setEstadoDTO(this.catalogosValoresService
                                .buscarId(this.utilConstantes.getGlobalCatalogosValores().get(
                                        Constantes.EstadoDocumento.ENVIO_COLA_NOTIFICACIONES)));
                        this.expedienteDocService.guardarConHistorico(documento,
                                UserUtils.getUserName().toUpperCase());

                        // Actualización de estado del expediente (260 -> 253, 261 -> 254)
                        if (nuevoEstadoDTO != null) {
                            expActualizar = this.expedienteService
                                    .buscarIdSimple(idExpediente, Boolean.FALSE);
                            expActualizar.setEstadoDTO(nuevoEstadoDTO);
                            this.expedienteService.guardar(expActualizar);
                        }

                        insertados++;
                    }
                } catch (ServiceException e) {
                    log.error("Error al enviar a portafirmas definitivo el expediente "
                            + idExpediente, e);
                    error = true;
                    if (e.getMessage() != null && !e.getMessage().trim().isEmpty()) {
                        mensajeErrorEspecifico = e.getMessage();
                    }
                }
            }

            if (insertados > 0 && !error) {
                AtlasMessageUtils.addInfoMessageFromBundle(
                        ConstantesWeb.Mensajes.ENVIO_COLA_PORTAFIRMAS_CORRECTO);
            } else if (error) {
                if (mensajeErrorEspecifico != null) {
                    AtlasMessageUtils.addErrorMessage(mensajeErrorEspecifico);
                } else {
                    AtlasMessageUtils
                            .addErrorMessageFromBundle(ConstantesWeb.Err.ERROR_ENVIAR_PORTAFIRMA);
                }
            }
        } catch (Exception e) {
            log.error("Error general en el envío definitivo a Portafirmas", e);
            if (e.getMessage() != null && !e.getMessage().trim().isEmpty()) {
                AtlasMessageUtils.addErrorMessage(e.getMessage());
            } else {
                AtlasMessageUtils
                        .addErrorMessageFromBundle(ConstantesWeb.Err.ERROR_ENVIAR_PORTAFIRMA);
            }
        }
    }


    // =========================================================================
    // 5. MÉTODOS DE HABILITACIÓN / BLOQUEO DE BOTONES
    // =========================================================================
    public boolean habilitarBotonSubirPropuestaDefinitiva(Boolean esModoConsulta) {
        Integer idConv = this.obtenerIdConvocatoriaActual();
        if (idConv == null) {
            log.debug("habilitarBotonSubirPropuestaDefinitiva -> false: idConv null");
            return false;
        }
        if (Boolean.TRUE.equals(esModoConsulta)
                || (this.convocatoriasBean != null && Boolean.TRUE.equals(this.convocatoriasBean.isModoConsulta()))) {
            log.debug("habilitarBotonSubirPropuestaDefinitiva -> false: modoConsulta true");
            return false;
        }
        if (Boolean.TRUE.equals(this.infoUsuarioBean.getRolGestorExterno())) {
            log.debug("habilitarBotonSubirPropuestaDefinitiva -> false: rolGestorExterno");
            return false;
        }
        if (this.hayRegistrosEnPendienteGestionDefinitivo()) {
            log.debug("habilitarBotonSubirPropuestaDefinitiva -> false: hay registros en Pendiente gestion");
            return false;
        }
        try {
            Integer idTramiteDef = this.utilConstantes.getGlobalCatalogosValores()
                    .get(Constantes.Tramite.RESOLUCION_CONVOCATORIA_DEFINITIVO); // 1918
            List<Integer> estadosPendientes = Arrays.asList(
                    this.utilConstantes.getGlobalCatalogosValores().get(
                            Constantes.EstadoExpediente.PENDIENTE_PROPUESTA_RESOLUCION_CONCEDIDO_DEFINITIVO), // 260
                    this.utilConstantes.getGlobalCatalogosValores().get(
                            Constantes.EstadoExpediente.PENDIENTE_PROPUESTA_RESOLUCION_DENEGADO_DEFINITIVO)); // 261

            List<PropuestaResolucionDTO> expedientes = this.expedienteDAO
                    .listaPropuestaResolucion(idConv, estadosPendientes);
            if (expedientes == null || expedientes.isEmpty()) {
                log.debug("habilitarBotonSubirPropuestaDefinitiva -> false: sin expedientes en 260/261");
                return false;
            }
            for (PropuestaResolucionDTO elemento : expedientes) {
                if (Boolean.TRUE.equals(this.documentoPtfrService.consultarDocumentoPortafirmaPorTramite(
                        elemento.getIdExpediente(), idTramiteDef))) {
                    log.debug("habilitarBotonSubirPropuestaDefinitiva -> false: expediente {} ya enviado a PTFR",
                            elemento.getIdExpediente());
                    return false;
                }
            }
            return true;
        } catch (Exception e) {
            log.error("Error en habilitarBotonSubirPropuestaDefinitiva", e);
            return false;
        }
    }

    private Integer obtenerIdConvocatoriaActual() {
        if (this.idConvocatoria != null) {
            return this.idConvocatoria;
        }
        if (this.convocatoriasBean != null && this.convocatoriasBean.getConvocatoriaDTO() != null) {
            this.idConvocatoria = this.convocatoriasBean.getConvocatoriaDTO().getIdConvocatoria();
        }
        return this.idConvocatoria;
    }

    public Boolean habilitarDescargarPropuestaDefinitiva() {
        Integer idConv = this.obtenerIdConvocatoriaActual();
        if (idConv == null || Boolean.TRUE.equals(this.infoUsuarioBean.getRolGestorExterno())) {
            return Boolean.FALSE;
        }
        try {
            Integer idTramiteDef = this.utilConstantes.getGlobalCatalogosValores()
                    .get(Constantes.Tramite.RESOLUCION_CONVOCATORIA_DEFINITIVO); // 1918
            Integer idTipoDocDef = this.utilConstantes.getGlobalCatalogosValores()
                    .get(Constantes.TipoDocumento.PROPUESTA_RESOLUCION_DEFINITIVA);
            List<Integer> estadosVisibles = Arrays.asList(this.utilConstantes
                    .getGlobalCatalogosValores()
                    .get(Constantes.EstadoExpediente.PENDIENTE_PROPUESTA_RESOLUCION_CONCEDIDO_DEFINITIVO), // 260
                    this.utilConstantes.getGlobalCatalogosValores().get(
                            Constantes.EstadoExpediente.PENDIENTE_PROPUESTA_RESOLUCION_DENEGADO_DEFINITIVO), // 261
                    this.utilConstantes.getGlobalCatalogosValores().get(
                            Constantes.EstadoExpediente.PROPUESTA_RESOLUCION_CONCEDIDO_DEFINITIVO)); // 253
//                    this.utilConstantes.getGlobalCatalogosValores().get(
//                            Constantes.EstadoExpediente.PROPUESTA_RESOLUCION_DENEGADO_DEFINITIVO), // 254
//                    this.utilConstantes.getGlobalCatalogosValores()
//                            .get(Constantes.EstadoExpediente.CONCEDIDO_DEFINITIVO_ANTES_ACEPTADO), // 246
//                    this.utilConstantes.getGlobalCatalogosValores()
//                            .get(Constantes.EstadoExpediente.DENEGADO_DEFINITIVO)); // 222
            List<PropuestaResolucionDTO> expedientes = this.expedienteDAO
                    .listaPropuestaResolucion(idConv, estadosVisibles);
            if (expedientes == null || expedientes.isEmpty()) {
                return Boolean.FALSE;
            }
            for (PropuestaResolucionDTO elemento : expedientes) {
                ExpedienteDocDTO documento = this.getDocumentoResolucionProvisional(
                        elemento.getIdExpediente(), idTipoDocDef, idTramiteDef);
                if (documento != null && documento.getCdFica() != null) {
                    return Boolean.TRUE;
                }
            }
        } catch (Exception e) {
            log.error("Error en habilitarDescargarPropuestaDefinitiva", e);
        }
        return Boolean.FALSE;
    }

    public boolean habilitarEnviarPropuestaDefPortafirmas(Boolean esModoConsulta) {
        Integer idConv = this.obtenerIdConvocatoriaActual();
        if (idConv == null || Boolean.TRUE.equals(esModoConsulta)
                || Boolean.TRUE.equals(this.infoUsuarioBean.getRolGestorExterno())) {
            return false;
        }
        try {
            Integer idTramiteDef = this.utilConstantes.getGlobalCatalogosValores()
                    .get(Constantes.Tramite.RESOLUCION_CONVOCATORIA_DEFINITIVO); // 1918
            Integer idTipoDocDef = this.utilConstantes.getGlobalCatalogosValores()
                    .get(Constantes.TipoDocumento.PROPUESTA_RESOLUCION_DEFINITIVA);
            List<Integer> estadosPendientes = Arrays.asList(
                    this.utilConstantes.getGlobalCatalogosValores().get(
                            Constantes.EstadoExpediente.PENDIENTE_PROPUESTA_RESOLUCION_CONCEDIDO_DEFINITIVO), // 260
                    this.utilConstantes.getGlobalCatalogosValores().get(
                            Constantes.EstadoExpediente.PENDIENTE_PROPUESTA_RESOLUCION_DENEGADO_DEFINITIVO)); // 261
            List<PropuestaResolucionDTO> expedientes = this.expedienteDAO
                    .listaPropuestaResolucion(idConv, estadosPendientes);
            if (expedientes == null || expedientes.isEmpty()) {
                return false;
            }
            boolean existeFichero = false;
            for (PropuestaResolucionDTO elemento : expedientes) {
                if (Boolean.TRUE
                        .equals(this.documentoPtfrService.consultarDocumentoPortafirmaPorTramite(
                                elemento.getIdExpediente(), idTramiteDef))) {
                    return false;
                }
                if (!existeFichero) {
                    ExpedienteDocDTO doc = this.getDocumentoResolucionProvisional(
                            elemento.getIdExpediente(), idTipoDocDef, idTramiteDef);
                    if (doc != null && doc.getCdFica() != null) {
                        existeFichero = true;
                    }
                }
            }
            return existeFichero;
        } catch (Exception e) {
            log.error("Error en habilitarEnviarPropuestaDefPortafirmas", e);
            return false;
        }
    }
    
    private AtlasListAndCount<PropuestaResolucionDTO> obtenerResolucionProvisionalComite(
            int index, int pageSize, List<Integer> estados) {
        AtlasListAndCount<PropuestaResolucionDTO> resultado = new AtlasListAndCount<>();
        List<PropuestaResolucionDTO> listado = new ArrayList<>();

        if (this.idConvocatoria != null) {
            List<Integer> idsEstadoComite = new ArrayList<>();
            for (Integer estado : estados) {
                idsEstadoComite.add(this.utilConstantes.getGlobalCatalogosValores().get(estado));
            }
            List<PropuestaResolucionDTO> expedientes = this.expedienteDAO
                    .listaPropuestaResolucionComite(this.idConvocatoria, idsEstadoComite);
            listado = this.agruparMotivosPropuestaResolucion(expedientes);
        }

        resultado.setTotal(listado.size());
        if (pageSize < 0) {
            resultado.setResultados(listado);
        } else if (index < listado.size()) {
            resultado.setResultados(new ArrayList<>(
                    listado.subList(index, Math.min(index + pageSize, listado.size()))));
        } else {
            resultado.setResultados(new ArrayList<>());
        }
        return resultado;
    }

    public boolean habilitarEnviarPropuestaProvPortafirmas(Boolean esModoConsulta) {
        if (this.idConvocatoria == null || Boolean.TRUE.equals(esModoConsulta)
                || Boolean.TRUE.equals(this.infoUsuarioBean.getRolGestorExterno())) {
            return false;
        }

        try {
            Integer idTramiteProv = this.utilConstantes.getGlobalCatalogosValores()
                    .get(Constantes.Tramite.RESOLUCION_CONVOCATORIA_PROVISIONAL);
            Integer idTipoDocProv = this.utilConstantes.getGlobalCatalogosValores()
                    .get(Constantes.TipoDocumento.PROPUESTA_RESOLUCION_PROVISIONAL);

            List<Integer> estadosComite = this.obtenerIdsEstadosComiteProvisional();

            List<PropuestaResolucionDTO> expedientes = this.expedienteDAO
                    .listaPropuestaResolucionComite(this.idConvocatoria, estadosComite);

            if (expedientes == null || expedientes.isEmpty()) {
                return false;
            }

            // Habilitamos si existe al menos UN expediente pendiente de enviar que ya tenga fichero FICA subido
            for (PropuestaResolucionDTO elemento : expedientes) {
                boolean yaEnviado = Boolean.TRUE.equals(this.documentoPtfrService
                        .consultarDocumentoPortafirmaPorTramite(elemento.getIdExpediente(), idTramiteProv));
                if (!yaEnviado) {
                    ExpedienteDocDTO doc = this.getDocumentoResolucionProvisional(
                            elemento.getIdExpediente(), idTipoDocProv, idTramiteProv);
                    if (doc != null && doc.getCdFica() != null) {
                        return true;
                    }
                }
            }

            return false;
        } catch (Exception e) {
            log.error("Error en habilitarEnviarPropuestaProvPortafirmas", e);
            return false;
        }
    }

    private List<Integer> obtenerIdsEstadosComiteProvisional() {
        List<Integer> estadosComite = new ArrayList<>();
        for (Integer constante : Arrays.asList(
                Constantes.EstadoExpediente.PENDIENTE_PROPUESTA_RESOLUCION_CONCEDIDO_PROVISIONAL,   // 256
                Constantes.EstadoExpediente.PENDIENTE_PROPUESTA_RESOLUCION_DESESTIMADO_PROVISIONAL, // 257
                Constantes.EstadoExpediente.PENDIENTE_PROPUESTA_RESOLUCION_RESERVA_PROVISIONAL,     // 258
                Constantes.EstadoExpediente.PENDIENTE_PROPUESTA_RESOLUCION_SUSPENSO_PROVISIONAL     // 1990
        )) {
            Integer idValor = this.utilConstantes.getGlobalCatalogosValores().get(constante);
            if (idValor != null) {
                estadosComite.add(idValor);
            }
        }
        return estadosComite;
    }

    public AtlasListAndCount<PropuestaResolucionDTO> obtenerOtrosEstadosDefinitivo(
            final int index, final int pageSize, Object orderBean, Object filtros) {
        AtlasListAndCount<PropuestaResolucionDTO> resultado = new AtlasListAndCount<>();
        List<PropuestaResolucionDTO> listado = new ArrayList<>();

        Integer idConv = this.obtenerIdConvocatoriaActual();
        if (idConv != null) {
            List<Integer> idsEstadoExcluir = new ArrayList<>();
            for (Integer estado : Arrays.asList(
                    Constantes.EstadoExpediente.PENDIENTE_PROPUESTA_RESOLUCION_CONCEDIDO_DEFINITIVO, // 260
                    Constantes.EstadoExpediente.PENDIENTE_PROPUESTA_RESOLUCION_DENEGADO_DEFINITIVO,  // 261
                    Constantes.EstadoExpediente.INICIADA,                                            // 200
                    Constantes.EstadoExpediente.EXCLUIDO,                                            // 214
                    Constantes.EstadoExpediente.DESISTIDO,                                           // 213
                    Constantes.EstadoExpediente.DENEGADO_DEFINITIVO,                                 // 222 (Desestimado definitivo)
                    Constantes.EstadoExpediente.CONCEDIDO_DEFINITIVO,                                // 223 (Concedido definitivo)
                    Constantes.EstadoExpediente.RECHAZADO_DEFINITIVO,                                // 226 (Rechazado definitivo)
                    Constantes.EstadoExpediente.RENUNCIA_EXPRESA                                     // 220 (Renuncia expresa)
                    
                    ,
                    Constantes.EstadoExpediente.EXCLUIDO,                                           // 214
                    Constantes.EstadoExpediente.EXCLUIDOS_PROVISIONAL,                              // 249
                    Constantes.EstadoExpediente.PROPUESTA_RESOLUCION_EXCLUSION_DEFINITIVO,          // 251
                    Constantes.EstadoExpediente.DESISTIDO,                                          // 213
                    Constantes.EstadoExpediente.PROPUESTA_RESOLUCION_DESISTIMIENTO_DEFINITIVO,      // 213
                    Constantes.EstadoExpediente.DESISTIDO_PROVISIONAL                               // 248
                    
                    ,
                    Constantes.EstadoExpediente.PROPUESTA_RESOLUCION_CONCEDIDO_DEFINITIVO,  // 253
                    Constantes.EstadoExpediente.PROPUESTA_RESOLUCION_DENEGADO_DEFINITIVO    // 254
                    
                    ,
                    Constantes.EstadoExpediente.PENDIENTE_PROPUESTA_RESOLUCION_CONCESION_CONCEDIDO_DEFINITIVO,  // 262
                    Constantes.EstadoExpediente.PENDIENTE_PROPUESTA_RESOLUCION_CONCESION_DENEGADO_DEFINITIVO    // 263
                    
//                    ,
//                    Constantes.EstadoExpediente.EN_TRAMITACION_PRESENTADA,
//                    Constantes.EstadoExpediente.PENDIENTE_SUBSANACION_REQUISITOS,
//                    Constantes.EstadoExpediente.APROBADO_PROVISIONAL,
//                    Constantes.EstadoExpediente.DENEGADO_PROVISIONAL
                    
            )) {

                Integer idValor = this.utilConstantes.getGlobalCatalogosValores().get(estado);
                if (idValor != null) {
                    idsEstadoExcluir.add(idValor);
                }
            }

            List<PropuestaResolucionDTO> expedientes = this.expedienteDAO
                    .listaPropuestaResolucionExcluyendoEstados(idConv, idsEstadoExcluir);
            listado = this.agruparMotivosPropuestaResolucion(expedientes);
        }

        resultado.setTotal(listado.size());
        if (pageSize < 0) {
            resultado.setResultados(listado);
        } else if (index < listado.size()) {
            resultado.setResultados(new ArrayList<>(
                    listado.subList(index, Math.min(index + pageSize, listado.size()))));
        } else {
            resultado.setResultados(new ArrayList<>());
        }
        return resultado;
    }

    /**
     * Consulta una sola vez por petición si SAII_CONVOCATORIA.IT_NOTIF_RES_DEF = 'N'
     * (oculta botones) o 'S'/NULL (muestra botones y activa control de pendientes).
     */
    private void cargarIndicadoresConvocatoriaPropuestaDefinitiva() {
        Integer idConv = this.obtenerIdConvocatoriaActual();
        if (idConv == null) {
            return;
        }
        if (idConv.equals(this.idConvocatoriaIndicadoresConsultados)) {
            return;
        }
        this.idConvocatoriaIndicadoresConsultados = idConv;

        Convocatoria entidad = this.convocatoriaDAO.find(idConv);
        String itNotifResDef = entidad != null ? entidad.getItNotifResDef() : null;

        // Botones ocultos solo cuando es 'N'
        this.mostrarBotoneraPropDef = !"N".equalsIgnoreCase(itNotifResDef);

        // Mensaje y bloqueo de subida SOLO cuando es exactamente 'S'
        this.notifResDefActivo = "S".equalsIgnoreCase(itNotifResDef);

        // Indicador para mostrar el botón "Confirmar la resolución definitiva"
        this.notifResDefInactivo = "N".equalsIgnoreCase(itNotifResDef);
    }



    /**
     * Oculta la botonera de Propuesta Resolución Definitiva cuando IT_NOTIF_RES_DEF = 'N'.
     */
    public boolean habilitarBotoneraPropuestaDefinitiva() {
        this.cargarIndicadoresConvocatoriaPropuestaDefinitiva();
        return this.mostrarBotoneraPropDef;
    }

//    /**
//     * Muestra el mensaje superior y bloquea la subida en Definitiva siempre que
//     * SAII_CONVOCATORIA.IT_NOTIF_RES_DEF = 'S', sin depender de la tabla Pendiente gestión.
//     */
//    public boolean isExistenExpedientesPendientesGestionDefinitivo() {
//        this.cargarIndicadoresConvocatoriaPropuestaDefinitiva();
//        return this.notifResDefActivo;
//    }
    
    /**
     * Comprueba una sola vez por petición si existen registros en la tabla Pendiente gestión.
     */
    private boolean hayRegistrosEnPendienteGestionDefinitivo() {
        if (this.existenPendientesGestionDefinitivo == null) {
            AtlasListAndCount<PropuestaResolucionDTO> resultado =
                    this.obtenerOtrosEstadosDefinitivo(0, 1, null, null);
            this.existenPendientesGestionDefinitivo =
                    resultado != null && resultado.getTotal() > 0;
        }
        return this.existenPendientesGestionDefinitivo;
    }

    /**
     * Renderiza el botón (habilitado o deshabilitado) cuando IT_NOTIF_RES_DEF = 'N'.
     */
    public boolean mostrarBotonConfirmarResolucionDefinitiva() {
        Integer idConv = this.obtenerIdConvocatoriaActual();
        if (idConv == null || Boolean.TRUE.equals(this.infoUsuarioBean.getRolGestorExterno())) {
            return false;
        }
        this.cargarIndicadoresConvocatoriaPropuestaDefinitiva();
        return this.notifResDefInactivo;
    }

    /**
     * Habilita el botón solo si no hay pendientes de gestión, no está en modo consulta
     * y existe al menos un expediente en 260 o 261 pendiente de confirmar.
     */
    public boolean habilitarBotonConfirmarResolucionDefinitiva(Boolean esModoConsulta) {
        if (!this.mostrarBotonConfirmarResolucionDefinitiva()) {
            return false;
        }
        if (Boolean.TRUE.equals(esModoConsulta)
                || (this.convocatoriasBean != null && Boolean.TRUE.equals(this.convocatoriasBean.isModoConsulta()))) {
            return false;
        }
        if (this.hayRegistrosEnPendienteGestionDefinitivo()) {
            return false;
        }
        Integer idConv = this.obtenerIdConvocatoriaActual();
        List<Integer> estadosOrigen = Arrays.asList(
                this.utilConstantes.getGlobalCatalogosValores().get(
                        Constantes.EstadoExpediente.PENDIENTE_PROPUESTA_RESOLUCION_CONCEDIDO_DEFINITIVO),
                this.utilConstantes.getGlobalCatalogosValores().get(
                        Constantes.EstadoExpediente.PENDIENTE_PROPUESTA_RESOLUCION_DENEGADO_DEFINITIVO));
        List<PropuestaResolucionDTO> pendientes = this.expedienteDAO
                .listaPropuestaResolucion(idConv, estadosOrigen);
        return pendientes != null && !pendientes.isEmpty();
    }


    /**
     * Ejecuta el paso de estado: 260 -> 262 y 261 -> 263.
     */
    public void confirmarResolucionDefinitiva() {
        if (!this.habilitarBotonConfirmarResolucionDefinitiva(null)) {
            this.cerrarDialogConfirmarResolucionDefinitiva();
            return;
        }
        try {
            Integer idConv = this.obtenerIdConvocatoriaActual();
            Integer idEstado260 = this.utilConstantes.getGlobalCatalogosValores().get(Constantes.EstadoExpediente.PENDIENTE_PROPUESTA_RESOLUCION_CONCEDIDO_DEFINITIVO); // 260
            Integer idEstado261 = this.utilConstantes.getGlobalCatalogosValores().get(Constantes.EstadoExpediente.PENDIENTE_PROPUESTA_RESOLUCION_DENEGADO_DEFINITIVO); // 261
            Integer idEstado262 = this.utilConstantes.getGlobalCatalogosValores().get(Constantes.EstadoExpediente.PENDIENTE_PROPUESTA_RESOLUCION_CONCESION_CONCEDIDO_DEFINITIVO); // 262
            Integer idEstado263 = this.utilConstantes.getGlobalCatalogosValores().get(Constantes.EstadoExpediente.PENDIENTE_PROPUESTA_RESOLUCION_CONCESION_DENEGADO_DEFINITIVO); // 263

            CatalogosValoresDTO estado262DTO = this.catalogosValoresService.buscarId(idEstado262);
            CatalogosValoresDTO estado263DTO = this.catalogosValoresService.buscarId(idEstado263);

            List<PropuestaResolucionDTO> expedientes = this.expedienteDAO
                    .listaPropuestaResolucion(idConv, Arrays.asList(idEstado260, idEstado261));

            for (PropuestaResolucionDTO item : expedientes) {
                ExpedienteDTO exp = this.expedienteService.buscarIdSimple(item.getIdExpediente(), Boolean.TRUE);
                if (exp != null && exp.getEstadoDTO() != null) {
                    Integer estadoActual = exp.getEstadoDTO().getIdValor();
                    if (Objects.equals(idEstado260, estadoActual) && estado262DTO != null) {
                        exp.setEstadoDTO(estado262DTO);
                        this.expedienteService.guardar(exp);
                    } else if (Objects.equals(idEstado261, estadoActual) && estado263DTO != null) {
                        exp.setEstadoDTO(estado263DTO);
                        this.expedienteService.guardar(exp);
                    }
                }
            }

            this.cerrarDialogConfirmarResolucionDefinitiva();
            AtlasMessageUtils.addInfoMessage("Resolución definitiva confirmada correctamente.");
        } catch (Exception e) {
            log.error("Error al confirmar la resolución definitiva", e);
            this.cerrarDialogConfirmarResolucionDefinitiva();
            AtlasMessageUtils.addErrorMessage("Error al confirmar la resolución definitiva.");
        }
    }

    /**
     * Abre el popup de confirmación.
     */
    public void abrirDialogConfirmarResolucionDefinitiva() {
        if (!this.habilitarBotonConfirmarResolucionDefinitiva(null)) {
            return;
        }
        PrimefacesUtils.mostrarPopupPF("dialogConfirmarResolucionDefinitiva");
    }

    public void cerrarDialogConfirmarResolucionDefinitiva() {
        PrimefacesUtils.ocultarPopupPF("dialogConfirmarResolucionDefinitiva");
    }

    /**
     * Calcula N y M directamente al renderizar el mensaje del diálogo.
     */
    public String getMensajeConfirmarResolucionDefinitiva() {
        Integer idConv = this.obtenerIdConvocatoriaActual();
        int totalConcedido = 0;
        int totalDenegado = 0;

        if (idConv != null) {
            Integer idEstado260 = this.utilConstantes.getGlobalCatalogosValores().get(Constantes.EstadoExpediente.PENDIENTE_PROPUESTA_RESOLUCION_CONCEDIDO_DEFINITIVO); // 260
            Integer idEstado261 = this.utilConstantes.getGlobalCatalogosValores().get(Constantes.EstadoExpediente.PENDIENTE_PROPUESTA_RESOLUCION_DENEGADO_DEFINITIVO); // 261

            List<PropuestaResolucionDTO> lista260 = this.expedienteDAO
                    .listaPropuestaResolucion(idConv, Collections.singletonList(idEstado260));
            List<PropuestaResolucionDTO> lista261 = this.expedienteDAO
                    .listaPropuestaResolucion(idConv, Collections.singletonList(idEstado261));

            totalConcedido = this.agruparMotivosPropuestaResolucion(lista260).size();
            totalDenegado = this.agruparMotivosPropuestaResolucion(lista261).size();
        }

        return "Se marcarán " + totalConcedido
                + " expedientes como propuesta de resolución concedido definitivo y "
                + totalDenegado
                + " como propuesta de resolución denegado definitivo. Esta acción no se notifica al solicitante. ¿Desea continuar?";
    }

    /**
     * Habilita el botón Revertir cuando IT_NOTIF_RES_DEF = 'N', no está en modo consulta
     * y existe al menos un expediente ya confirmado en estado 262 o 263.
     */
    public boolean habilitarBotonRevertirResolucionDefinitiva(Boolean esModoConsulta) {
        if (!this.mostrarBotonConfirmarResolucionDefinitiva()) {
            return false;
        }
        if (Boolean.TRUE.equals(esModoConsulta)
                || (this.convocatoriasBean != null && Boolean.TRUE.equals(this.convocatoriasBean.isModoConsulta()))) {
            return false;
        }
        Integer idConv = this.obtenerIdConvocatoriaActual();
        Integer idEstado262 = this.utilConstantes.getGlobalCatalogosValores()
                .get(Constantes.EstadoExpediente.PENDIENTE_PROPUESTA_RESOLUCION_CONCESION_CONCEDIDO_DEFINITIVO);
        Integer idEstado263 = this.utilConstantes.getGlobalCatalogosValores()
                .get(Constantes.EstadoExpediente.PENDIENTE_PROPUESTA_RESOLUCION_CONCESION_DENEGADO_DEFINITIVO);

        List<Integer> estadosConfirmados = new ArrayList<>();
        if (idEstado262 != null) {
            estadosConfirmados.add(idEstado262);
        }
        if (idEstado263 != null) {
            estadosConfirmados.add(idEstado263);
        }
        if (estadosConfirmados.isEmpty()) {
            return false;
        }

        List<PropuestaResolucionDTO> confirmados = this.expedienteDAO
                .listaPropuestaResolucion(idConv, estadosConfirmados);
        return confirmados != null && !confirmados.isEmpty();
    }

    public void abrirDialogRevertirResolucionDefinitiva() {
        if (!this.habilitarBotonRevertirResolucionDefinitiva(null)) {
            return;
        }
        PrimefacesUtils.mostrarPopupPF("dialogRevertirResolucionDefinitiva");
    }

    public void cerrarDialogRevertirResolucionDefinitiva() {
        PrimefacesUtils.ocultarPopupPF("dialogRevertirResolucionDefinitiva");
    }

    public String getMensajeRevertirResolucionDefinitiva() {
        Integer idConv = this.obtenerIdConvocatoriaActual();
        int totalConcedido = 0;
        int totalDenegado = 0;

        if (idConv != null) {
            Integer idEstado262 = this.utilConstantes.getGlobalCatalogosValores()
                    .get(Constantes.EstadoExpediente.PENDIENTE_PROPUESTA_RESOLUCION_CONCESION_CONCEDIDO_DEFINITIVO);
            Integer idEstado263 = this.utilConstantes.getGlobalCatalogosValores()
                    .get(Constantes.EstadoExpediente.PENDIENTE_PROPUESTA_RESOLUCION_CONCESION_DENEGADO_DEFINITIVO);

            if (idEstado262 != null) {
                List<PropuestaResolucionDTO> lista262 = this.expedienteDAO
                        .listaPropuestaResolucion(idConv, Collections.singletonList(idEstado262));
                totalConcedido = this.agruparMotivosPropuestaResolucion(lista262).size();
            }
            if (idEstado263 != null) {
                List<PropuestaResolucionDTO> lista263 = this.expedienteDAO
                        .listaPropuestaResolucion(idConv, Collections.singletonList(idEstado263));
                totalDenegado = this.agruparMotivosPropuestaResolucion(lista263).size();
            }
        }

        return "Se revertirán " + totalConcedido
                + " expedientes a pendiente propuesta de resolución concedido definitivo y "
                + totalDenegado
                + " a pendiente propuesta de resolución denegado definitivo. ¿Desea continuar?";
    }

    /**
     * Revierte el paso de estado: 262 -> 260 y 263 -> 261.
     */
    public void revertirResolucionDefinitiva() {
        if (!this.habilitarBotonRevertirResolucionDefinitiva(null)) {
            this.cerrarDialogRevertirResolucionDefinitiva();
            return;
        }
        try {
            Integer idConv = this.obtenerIdConvocatoriaActual();
            Integer idEstado260 = this.utilConstantes.getGlobalCatalogosValores()
                    .get(Constantes.EstadoExpediente.PENDIENTE_PROPUESTA_RESOLUCION_CONCEDIDO_DEFINITIVO);
            Integer idEstado261 = this.utilConstantes.getGlobalCatalogosValores()
                    .get(Constantes.EstadoExpediente.PENDIENTE_PROPUESTA_RESOLUCION_DENEGADO_DEFINITIVO);
            Integer idEstado262 = this.utilConstantes.getGlobalCatalogosValores()
                    .get(Constantes.EstadoExpediente.PENDIENTE_PROPUESTA_RESOLUCION_CONCESION_CONCEDIDO_DEFINITIVO);
            Integer idEstado263 = this.utilConstantes.getGlobalCatalogosValores()
                    .get(Constantes.EstadoExpediente.PENDIENTE_PROPUESTA_RESOLUCION_CONCESION_DENEGADO_DEFINITIVO);

            CatalogosValoresDTO estado260DTO = this.catalogosValoresService.buscarId(idEstado260);
            CatalogosValoresDTO estado261DTO = this.catalogosValoresService.buscarId(idEstado261);

            List<PropuestaResolucionDTO> expedientes = this.expedienteDAO
                    .listaPropuestaResolucion(idConv, Arrays.asList(idEstado262, idEstado263));

            for (PropuestaResolucionDTO item : expedientes) {
                ExpedienteDTO exp = this.expedienteService.buscarIdSimple(item.getIdExpediente(), Boolean.TRUE);
                if (exp != null && exp.getEstadoDTO() != null) {
                    Integer estadoActual = exp.getEstadoDTO().getIdValor();
                    if (Objects.equals(idEstado262, estadoActual) && estado260DTO != null) {
                        exp.setEstadoDTO(estado260DTO);
                        this.expedienteService.guardar(exp);
                    } else if (Objects.equals(idEstado263, estadoActual) && estado261DTO != null) {
                        exp.setEstadoDTO(estado261DTO);
                        this.expedienteService.guardar(exp);
                    }
                }
            }

            this.cerrarDialogRevertirResolucionDefinitiva();
            AtlasMessageUtils.addInfoMessage("Resolución definitiva revertida correctamente.");
        } catch (Exception e) {
            log.error("Error al revertir la resolución definitiva", e);
            this.cerrarDialogRevertirResolucionDefinitiva();
            AtlasMessageUtils.addErrorMessage("Error al revertir la resolución definitiva.");
        }
    }


}