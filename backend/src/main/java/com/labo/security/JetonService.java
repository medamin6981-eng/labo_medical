package com.labo.security;

import com.labo.common.LaboProperties;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;

/** Fabrique le jeton JWT remis à la connexion (valable labo.jwt.duree-heures). */
@Service
public class JetonService {

    private final JwtEncoder encoder;
    private final LaboProperties props;

    public JetonService(JwtEncoder encoder, LaboProperties props) {
        this.encoder = encoder;
        this.props = props;
    }

    public String generer(Utilisateur u) {
        Instant maintenant = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("labo-medical")
                .issuedAt(maintenant)
                .expiresAt(maintenant.plus(Duration.ofHours(props.jwt().dureeHeures())))
                .subject(String.valueOf(u.getId()))
                .claim("role", u.getRole().name())
                .claim("email", u.getEmail())
                .build();
        JwsHeader entete = JwsHeader.with(MacAlgorithm.HS256).build();
        return encoder.encode(JwtEncoderParameters.from(entete, claims)).getTokenValue();
    }
}
