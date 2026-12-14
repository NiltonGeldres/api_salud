package com.api_salud.api_salud.service;

import java.util.concurrent.ConcurrentHashMap;

import com.api_salud.api_salud.request.AtencionMedicaConfirmarFirmaRequest;
import com.api_salud.api_salud.request.AtencionMedicaRequest;
import com.api_salud.api_salud.request.DocumentoPresignedUrlRequest;
import com.api_salud.api_salud.response.AtencionMedicaResponse;
import com.api_salud.api_salud.response.DocumentoPresignedUrlResponse;
import com.fasterxml.jackson.databind.node.ObjectNode;

public interface AtencionMedicaService {

    
	
    /**
     * Orquesta el flujo de registro o actualización de una atención médica completa.
     * Convierte el árbol del Request a formato JSONB y delega la lógica transaccional 
     * directamente al motor de la base de datos PostgreSQL.
     *
     * @param request Payload estructurado con la cabecera y el detalle de la consulta médica.
     * @return AtencionMedicaResponse Metadatos de éxito y el ID definitivo de la atención.
     */
	// Crear un borrador nuevo
    AtencionMedicaResponse guardarBorrador(AtencionMedicaRequest request);

    // Actualizar borrador existente
    AtencionMedicaResponse actualizarBorrador(AtencionMedicaRequest request);

    // Guardar completo / Finalizar
    AtencionMedicaResponse guardarAtencionMedica(AtencionMedicaRequest request);
    
	AtencionMedicaResponse firmarAtencion(Long idAtencion);
	//String obtenerJsonAtencion(Long idAtencion);
	ObjectNode obtenerJsonAtencion(Long idAtencion);	
//	AtencionMedicaResponse prepararPdf(Long idAtencion);

	/**
	 * PASO 2: Generación del borrador PDF y congelamiento de Hash SHA-256
	 * Estado en BD: PENDIENTE_FIRMA
	 */
	//AtencionMedicaResponse prepararPdf(AtencionMedicaRequest request);
	ObjectNode prepararPdf(AtencionMedicaRequest request);
	
	String listarAtencionesPendientesFirma( Integer idMedico);
	
	public ObjectNode confirmarFirmaYObtenerJson(AtencionMedicaConfirmarFirmaRequest dto) ;

	String obtenerPanelHistoriaClinica(Integer idPaciente);	
	
//	DocumentoPresignedUrlResponse obtenerUrlDocumento(Long idAtencion, String tipoDocumento);

	DocumentoPresignedUrlResponse obtenerUrlPresignedDocumento(DocumentoPresignedUrlRequest request);	
}