package cat.copernic.demo.TestService;

import cat.copernic.demo.entities.Usuari;
import cat.copernic.demo.repository.UsuariRepository;
import cat.copernic.demo.service.UsuariService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UsuariServiceTest {

    @Mock
    private UsuariRepository usuariRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UsuariService usuariService;

    @Test
    void testRegistrarUsuari_Exit() throws Exception {
        // Preparo les dades de prova
        Usuari nou = new Usuari();
        nou.setDni("12345678Z");
        nou.setEmail("test@test.com");
        nou.setPassword("1234");

        // Simulo que no hi ha duplicats a la BD
        when(usuariRepository.existsByDni(anyString())).thenReturn(false);
        when(usuariRepository.existsByEmail(anyString())).thenReturn(false);
        when(passwordEncoder.encode("1234")).thenReturn("hashed_pw");
        when(usuariRepository.save(any(Usuari.class))).thenAnswer(i -> i.getArguments()[0]);

        // Executo la lògica de registre
        Usuari resultat = usuariService.registrarUsuari(nou);

        // Verifico que s'ha assignat el rol correcte i s'ha encriptat la clau
        assertNotNull(resultat);
        assertEquals(Usuari.Rol.NO_REGISTRAT, resultat.getRol());
        assertEquals("hashed_pw", resultat.getPassword());
        verify(usuariRepository, times(1)).save(nou);
    }

    @Test
    void testRegistrarUsuari_DniDuplicat() {
        Usuari duplicat = new Usuari();
        duplicat.setDni("88888888X");

        // Forço que el repositori digui que ja existeix
        when(usuariRepository.existsByDni("88888888X")).thenReturn(true);

        // Espero que salti l'excepció de negoci
        assertThrows(Exception.class, () -> usuariService.registrarUsuari(duplicat));
        verify(usuariRepository, never()).save(any());
    }

    @Test
    void testBuscarUsuarisFiltres_NetejaDades() {
        // Passo strings buits per veure si el servei els neteja a null
        usuariService.buscarUsuarisFiltres("", "", "");

        // Verifico que la consulta al repo rep nulls en lloc de ""
        verify(usuariRepository).buscarClientsFiltres(null, null, null);
    }
}