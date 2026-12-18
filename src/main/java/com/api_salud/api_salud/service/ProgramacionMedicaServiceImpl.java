package com.api_salud.api_salud.service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.SqlParameter;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.api_salud.api_salud.dto.ProgramacionMedicaCabeceraDTO;
import com.api_salud.api_salud.entity.ProgramacionMedicaCabeceraEntity;
import com.api_salud.api_salud.entity.ProgramacionMedicaEntity;
import com.api_salud.api_salud.entity.TurnoDetalleEntity;
import com.api_salud.api_salud.entity.Usuario;
import com.api_salud.api_salud.repository.ProgramacionMedicaDao;

import com.api_salud.api_salud.request.ProgramacionMedicaCrearDetalleRequest;
import com.api_salud.api_salud.request.ProgramacionMedicaCrearRequest;
import com.api_salud.api_salud.request.ProgramacionMedicaRequest;
import com.api_salud.api_salud.response.MedicoResponse;
import com.api_salud.api_salud.response.ProgramacionMedicaDiaResponse;
import com.api_salud.api_salud.response.ProgramacionMedicaMesResponse;
import com.api_salud.api_salud.response.ProgramacionMedicaResponse;

import java.sql.Types;
import java.text.DateFormat;
import java.text.Normalizer;
import java.text.SimpleDateFormat;

@Service
public class ProgramacionMedicaServiceImpl implements ProgramacionMedicaService{

	@Autowired
	ProgramacionMedicaDao programacionMedicaDao ;

	@Autowired
	ProgramacionMedicaCabeceraService  programacionMedicaCabeceraService ;
	
	@Autowired
	UsuarioService  usuarioService ;
	
	@Autowired
	MedicoService medicoService;
	
	@Autowired
	TurnoDetalleService  turnoDetalleService;
	
	@Autowired
	CitaService  citaService;

	
	@Override
    @Transactional
    public ProgramacionMedicaMesResponse programacionMedicoCrear(ProgramacionMedicaCrearRequest request, int idUsuario) {
        
        // 1. Validación preventiva: si no hay datos, no procesamos nada
        if (request.getProgramacion() == null || request.getProgramacion().isEmpty()) {
            return null;
        }

        // 2. Ejecución de la lógica masiva en la base de datos
        // Delegamos el JSON completo al DAO, que llamará al Procedimiento Almacenado de Reconciliación
        programacionMedicaDao.crearProgramacionMasiva(idUsuario, request.getProgramacion());

        // 3. Recarga inteligente del calendario
        // Extraemos mes y año de la primera fecha enviada para devolver el mes actualizado al Front-end
        try {
            String fechaBase = request.getProgramacion().get(0).getFecha(); // Formato esperado: YYYYMMDD
            int ano = Integer.parseInt(fechaBase.substring(0, 4));
            int mes = Integer.parseInt(fechaBase.substring(4, 6));

            // Retornamos el mes completo ya actualizado
            return null;
//            return programacionMedicoMesLeer(mes, ano, request.getIdMedico(), request.getIdEspecialidad());
            
        } catch (Exception e) {
            // Manejo de error si el formato de fecha del objeto es incorrecto
            throw new RuntimeException("Error al procesar la fecha para recargar el calendario", e);
        }
    }
	
	@Override
	public ProgramacionMedicaResponse medicoFecha(ProgramacionMedicaRequest request) {
		return programacionMedicaDao.programacionMedicoFecha(
					request.getIdMedico()
				  , request.getFecha()
				  , request.getIdEspecialidad()
				
				);

	}

	@Override
	public ProgramacionMedicaMesResponse programacionMedicoMesLeer(int mes, int ano, int idMedico, int idEspecialidad) {
	    // 1. Intento obtener la programación real de la base de datos
		System.out.println("programacionMedicoMesLeer");
	    List<ProgramacionMedicaCabeceraDTO> lista = programacionMedicaCabeceraService.xMedicoMesLeer(mes, ano, idMedico, idEspecialidad);
	    
	    // 2. CONTROL DE VACÍO: Si no hay datos, devolvemos el mes en blanco de inmediato
	    // Esto evita procesar el mapa y el bucle innecesariamente
	    if (lista == null || lista.isEmpty()) {
	        return programacionMedicoMesBlancoLeer(mes, ano, idMedico, idEspecialidad);
	    }

	    // 3. Si llegamos aquí, hay datos. Procedemos con la lógica optimizada de Mapa (O(1))
//	    int tiempoPromedio = medicoService.tiempoPromedioAtencion_leer(idMedico, idEspecialidad);
	    Map<Integer, ProgramacionMedicaCabeceraDTO> mapaProgramacion = new HashMap<>();
	    
	    for (ProgramacionMedicaCabeceraDTO dto : lista) {
	        try {
	            // Extraemos el día: YYYYMMDD -> DD
	            int dia = Integer.parseInt(dto.getFecha().substring(6, 8));
	            mapaProgramacion.put(dia, dto);
	        } catch (Exception e) {
	            // Ignorar errores de formato menores para no romper toda la consulta
	        }
	    }

	    List<ProgramacionMedicaDiaResponse> listaDias = new ArrayList<>(31);
	    LocalDate baseDate = LocalDate.of(ano, mes, 1);
	    int diasEnMes = baseDate.lengthOfMonth();
	    String prefijoFecha = String.format("%04d%02d", ano, mes);

	    for (int day = 1; day <= diasEnMes; day++) {
	        String fechaYYYYMMDD = prefijoFecha + String.format("%02d", day);
	        String dayOfWeekText = getFastDayOfWeek(baseDate.withDayOfMonth(day));
	        
	        ProgramacionMedicaDiaResponse p = new ProgramacionMedicaDiaResponse();
	        p.setId(day);
	        p.setDia(day);
	        p.setDiaSemana(dayOfWeekText);
	        p.setFecha(fechaYYYYMMDD);
//	        p.setTiempoPromedioAtencion(tiempoPromedio);
	        p.setTiempoPromedioAtencion(0);
	        p.setIdMedico(idMedico);
	        p.setIdEspecialidad(idEspecialidad);

	        // Búsqueda instantánea en el mapa
	        ProgramacionMedicaCabeceraDTO entidad = mapaProgramacion.get(day);

	        if (entidad != null) {
	            p.setIdProgramacion(entidad.getIdProgramacionMedicaCabecera());
	            p.setIdTurno(entidad.getIdTurno());
	            p.setColor(entidad.getColor());
	            p.setDescripcionTurno(entidad.getDescripcionTurno());
	            p.setIdServicio(entidad.getIdServicio());
	            p.setCodigoServicio(entidad.getCodigoServicio());
	        } else {
	            // Valores por defecto para días sin programación
	            p.setIdProgramacion(0);
	            p.setIdTurno(0);
	            p.setHoraInicio("");
	            p.setHoraFin("");
	            p.setIdServicio(0);
	            p.setIdDepartamento(0);
	        }
	        listaDias.add(p);
	    }

	    ProgramacionMedicaMesResponse response = new ProgramacionMedicaMesResponse();
	    response.setProgramacionMedicaDiaResponse(listaDias);
	    return response;
	}

	
	@Override		
	public ProgramacionMedicaMesResponse programacionMedicoMesBlancoLeer(int mes, int ano, int idMedico, int idEspecialidad) {
	    
	    // 1. Pre-cálculo de datos fijos
	    ProgramacionMedicaMesResponse response = new ProgramacionMedicaMesResponse();
	    List<ProgramacionMedicaDiaResponse> listaDias = new ArrayList<>(31); // Inicializar con tamaño esperado
	    
	    LocalDate date = LocalDate.of(ano, mes, 1);
	    int diasEnMes = date.lengthOfMonth();
	 //   int tiempoPromedio = medicoService.tiempoPromedioAtencion_leer(idMedico, idEspecialidad);
	    
	    // Usar un prefijo para la fecha para evitar formatear el año y mes 31 veces
	    // Resultado esperado: "202605"
	    String prefijoFecha = String.format("%04d%02d", ano, mes);

	    for (int day = 1; day <= diasEnMes; day++) {
	        LocalDate currentDate = date.withDayOfMonth(day);
	        
	        // 2. Optimización de Fecha: Concatenación simple en lugar de formatter.format
	        String fechaYYYYMMDD = prefijoFecha + String.format("%02d", day);
	        
	        // 3. Optimización de Día de Semana: Evitar transformaciones pesadas
	        String dayOfWeekText = getFastDayOfWeek(currentDate);

	        ProgramacionMedicaDiaResponse p = new ProgramacionMedicaDiaResponse();
	        p.setId(day);
	        p.setIdProgramacion(0);
	        p.setDia(day);
	        p.setDiaSemana(dayOfWeekText);
	        p.setFecha(fechaYYYYMMDD);
	        p.setHoraInicio("");
	        p.setHoraFin("");
//	        p.setTiempoPromedioAtencion(tiempoPromedio);
	        p.setTiempoPromedioAtencion(0);
	        p.setIdServicio(0);
	        p.setIdEspecialidad(idEspecialidad);
	        p.setIdDepartamento(0);
	        p.setIdMedico(idMedico);
	        
	        listaDias.add(p);
	    }
	    
	    response.setProgramacionMedicaDiaResponse(listaDias);
	    return response;	
	}

	
	private String getFastDayOfWeek(LocalDate date) {
	    switch (date.getDayOfWeek()) {
	        case MONDAY:    return "LU";
	        case TUESDAY:   return "MA";
	        case WEDNESDAY: return "MI";
	        case THURSDAY:  return "JU";
	        case FRIDAY:    return "VI";
	        case SATURDAY:  return "SA";
	        case SUNDAY:    return "DO";
	        default: return "";
	    }
	}
	
    private static String getTwoCharDayOfWeek(LocalDate date) {
        DayOfWeek dayOfWeek = date.getDayOfWeek();
        return dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault()).toUpperCase();        
    }	
		
    public static String removeAccents(String input) {
        String normalized = Normalizer.normalize(input, Normalizer.Form.NFD);
        return normalized.replaceAll("\\p{InCombiningDiacriticalMarks}+", "");
    }

   //Entity
    static class programacionResponse {
		int idProgramacion ;
		public int getIdProgramacion() {
				return idProgramacion;
		}
		public void setIdProgramacion(int idProgramacion) {
				this.idProgramacion = idProgramacion;
		}
	}
	

	
}



