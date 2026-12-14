package com.api_salud.api_salud.repository;

import java.util.List;
import java.util.Optional;

import com.api_salud.api_salud.dto.DocumentoAdjuntoDTO;

public interface AtencionMedicaRepository {
    public Optional<String> obtenerFirmaBase64Activa(Integer idFirmaImagen) ;	
	String obtenerPanelHistoriaClinicaJson(Integer idPaciente);	
    Long guardarAtencionMedicaCompleta(String jsonPayload);
   // void actualizarRutaPdf(Long idAtencion, String rutaPdf);
    String obtenerJsonAtencionPorId(Long idAtencion); // 🆕
    void actualizarEstadoFirma(Long idAtencion, String estadoFirma); // 🆕    
	void actualizarHashFirma(Long idAtencion, String hashFirma);
	void firmarAtencion(Long idAtencion, String hashFirma, String tipoFirma);
	void actualizarAtencionMedicaBorrador(Long idAtencion, String jsonPayload);
	Long guardarAtencionMedicaBorrador(String jsonPayload);
	String listarAtencionesPendientesFirma(Integer idEntidad, Integer idMedico);
	void actualizarRutasPdf(Long idAtencion, List<DocumentoAdjuntoDTO> documentos);
	public Long confirmarFirmaJson(Object payloadObjeto) ;	
}