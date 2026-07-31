package com.lmb.backend.service;

import com.lmb.backend.dto.CompanyProfileRequest;
import com.lmb.backend.entity.CompanyProfile;
import com.lmb.backend.entity.User;
import com.lmb.backend.repository.CompanyProfileRepository;
import com.lmb.backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class CompanyProfileService {

    @Autowired
    private CompanyProfileRepository companyProfileRepository;

    @Autowired
    private UserRepository userRepository;

    // Mengambil profil (mengambil data pertama, jika kosong buat *default*)
    public CompanyProfile getProfile() {
        return companyProfileRepository.findAll().stream().findFirst().orElseGet(() -> {
            CompanyProfile defaultProfile = new CompanyProfile();
            defaultProfile.setNamaPerusahaan("Rental Alat LMB");
            defaultProfile.setAlamat("Alamat belum diatur");
            defaultProfile.setTelepon("-");
            defaultProfile.setEmail("-");
            return companyProfileRepository.save(defaultProfile);
        });
    }

    // Memperbarui atau membuat profil perusahaan
    public CompanyProfile updateProfile(Long userId, CompanyProfileRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User tidak ditemukan"));

        if (!user.getRole().getNamaRole().equalsIgnoreCase("owner")) {
            throw new RuntimeException("Akses ditolak: Hanya Owner yang berhak mengubah profil perusahaan!");
        }

        CompanyProfile profile = companyProfileRepository.findAll().stream().findFirst()
                .orElse(new CompanyProfile());

        profile.setNamaPerusahaan(request.getNamaPerusahaan());
        profile.setAlamat(request.getAlamat());
        profile.setTelepon(request.getTelepon());
        profile.setEmail(request.getEmail());
        profile.setLogoUrl(request.getLogoUrl());
        profile.setSignatureUrl(request.getSignatureUrl());
        profile.setCatatanFooterInvoice(request.getCatatanFooterInvoice());
        profile.setCatatanFooterSuratJalan(request.getCatatanFooterSuratJalan());

        return companyProfileRepository.save(profile);
    }
}