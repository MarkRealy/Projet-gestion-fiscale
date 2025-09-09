package com.dgi.gestionfiscale.service.taxpayer;

import com.dgi.gestionfiscale.dto.taxpayer.TaxPayerCreateDTO;
import com.dgi.gestionfiscale.dto.taxpayer.TaxPayerResponseDTO;
import com.dgi.gestionfiscale.dto.taxpayer.TaxPayerUpdateDTO;
import com.dgi.gestionfiscale.model.enums.EntityType;
import com.dgi.gestionfiscale.model.enums.RegimeFiscal;
import com.dgi.gestionfiscale.model.TaxPayer;

import org.springframework.security.access.prepost.PreAuthorize;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface TaxPayerService {
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    TaxPayerResponseDTO createTaxPayer(TaxPayerCreateDTO dto);

    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN') or (hasRole('CONTRIBUABLE') and @taxPayerServiceImpl.isOwner(#id, authentication.principal.username))")
    TaxPayerResponseDTO getTaxPayerById(Long id);

    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN') or (hasRole('CONTRIBUABLE') and @taxPayerServiceImpl.isOwner(#id, authentication.principal.username))")
    TaxPayer getTaxPayerEntityById(Long id);

    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN') or (hasRole('CONTRIBUABLE') and @taxPayerServiceImpl.isOwnerByNif(#nif, authentication.principal.username))")
    TaxPayerResponseDTO getTaxPayerByNif(String nif);

    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN') or (hasRole('CONTRIBUABLE') and @taxPayerServiceImpl.isOwnerByNif(#nif, authentication.principal.username))")
    TaxPayer getTaxPayerEntityByNif(String nif);

    @PreAuthorize("isAuthenticated()")
    TaxPayer getTaxPayerByUsername(String username);

    @PreAuthorize("isAuthenticated()")
    Optional<TaxPayer> findTaxPayerByUsername(String username);

    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    List<TaxPayerResponseDTO> getAllTaxPayers();

    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    List<TaxPayerResponseDTO> findTaxPayersByRegistrationDate(LocalDate registrationDate);

    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    List<TaxPayerResponseDTO> findTaxPayersByEntityType(EntityType entityType);

    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    List<TaxPayerResponseDTO> findTaxPayersByEstSalarie(boolean estSalarie);

    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    List<TaxPayerResponseDTO> findTaxPayersByRegimeFiscal(RegimeFiscal regimeFiscal);

    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    TaxPayerResponseDTO updateTaxPayer(Long id, TaxPayerUpdateDTO dto);

    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    void deleteTaxPayerById(Long id);

    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    void deleteTaxPayerByNif(String nif);
}