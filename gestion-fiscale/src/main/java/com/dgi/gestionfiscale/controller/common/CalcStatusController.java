package com.dgi.gestionfiscale.controller.common;

// Import Service, DTOs
import com.dgi.gestionfiscale.service.common.CalcStatusService;
import com.dgi.gestionfiscale.dto.calcstatus.CalcStatusCreateDTO;
import com.dgi.gestionfiscale.dto.calcstatus.CalcStatusUpdateDTO;
import com.dgi.gestionfiscale.dto.calcstatus.CalcStatusResponseDTO;
// Import Validation
import jakarta.validation.Valid;
// Imports Spring et autres
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
// Imports Java et Logging
import java.net.URI;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestController
@RequestMapping("/api/common/calc-statuses")
public class CalcStatusController {

    private static final Logger logger = LoggerFactory.getLogger(CalcStatusController.class);
    private final CalcStatusService calcStatusService;

    @Autowired
    public CalcStatusController(CalcStatusService calcStatusService) {
        this.calcStatusService = calcStatusService;
    }

    @PostMapping
    public ResponseEntity<CalcStatusResponseDTO> createCalcStatus(@Valid @RequestBody CalcStatusCreateDTO dto) {
        CalcStatusResponseDTO responseDto = calcStatusService.createCalcStatus(dto);
        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(responseDto.getCalcStatusNo())
                .toUri();
        logger.info("Statut de calcul créé : ID={}", responseDto.getCalcStatusNo());
        return ResponseEntity.created(location).body(responseDto);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CalcStatusResponseDTO> getCalcStatusById(@PathVariable Integer id) {
        CalcStatusResponseDTO responseDto = calcStatusService.getCalcStatusById(id);
        logger.debug("Statut de calcul trouvé par ID : {}", id);
        return ResponseEntity.ok(responseDto);
    }

    @GetMapping("/description")
    public ResponseEntity<CalcStatusResponseDTO> getCalcStatusByDescription(@RequestParam(name = "description") String description) {
        CalcStatusResponseDTO responseDto = calcStatusService.getCalcStatusByDescription(description);
        logger.debug("Statut de calcul trouvé par description : {}", description);
        return ResponseEntity.ok(responseDto);
    }

    @GetMapping
    public ResponseEntity<List<CalcStatusResponseDTO>> getAllCalcStatuses() {
        List<CalcStatusResponseDTO> dtoList = calcStatusService.getAllCalcStatuses();
        logger.debug("Récupération de {} statuts de calcul.", dtoList.size());
        return ResponseEntity.ok(dtoList);
    }

    @PutMapping("/{id}")
    public ResponseEntity<CalcStatusResponseDTO> updateCalcStatus(@PathVariable Integer id, @Valid @RequestBody CalcStatusUpdateDTO dto) {
        CalcStatusResponseDTO responseDto = calcStatusService.updateCalcStatus(id, dto);
        logger.info("Statut de calcul mis à jour : ID={}", responseDto.getCalcStatusNo());
        return ResponseEntity.ok(responseDto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCalcStatus(@PathVariable Integer id) {
        calcStatusService.deleteCalcStatus(id);
        logger.info("Statut de calcul supprimé : ID={}", id);
        return ResponseEntity.noContent().build();
    }
}