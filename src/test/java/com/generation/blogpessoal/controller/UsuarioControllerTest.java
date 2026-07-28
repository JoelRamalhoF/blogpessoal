package com.generation.blogpessoal.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.Optional;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.TestRestTemplate;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureTestRestTemplate;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.generation.blogpessoal.model.Usuario;
import com.generation.blogpessoal.repository.UsuarioRepository;
import com.generation.blogpessoal.service.UsuarioService;
import com.generation.blogpessoal.util.JwtHelper;
import com.generation.blogpessoal.util.TestBuilder;

@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@AutoConfigureTestRestTemplate
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@TestMethodOrder(MethodOrderer.DisplayName.class)
public class UsuarioControllerTest {

	@Autowired
	private TestRestTemplate testRestTemplate;

	@Autowired
	private UsuarioService usuarioService;

	@Autowired
	private UsuarioRepository usuarioRepository;

	private static final String BASE_URL = "/usuarios";
	private static final String USUARIO = "root@root.com";
	private static final String SENHA = "rootroot";

	@BeforeAll
	void inicio() {
		usuarioRepository.deleteAll();
		usuarioService.cadastrarUsuario(TestBuilder.criarUsuario(null, "Root", USUARIO, SENHA));
	}

	@Test
	@DisplayName("01 - Deve cadastrar um novo usuário com sucesso")
	public void deveCadastrarUsuario() {
		// Implementação do teste para cadastrar um novo usuário

		// Given
		Usuario usuario = TestBuilder.criarUsuario(null, "Joel Ramalho", "joel@email.com.br", "12345678");
		// When
		// Corpo da Requisição
		HttpEntity<Usuario> corpoRequisicao = new HttpEntity<Usuario>(usuario);

		// Enviar a Requisição

		ResponseEntity<Usuario> resposta = testRestTemplate.exchange(BASE_URL + "/cadastrar", HttpMethod.POST,
				corpoRequisicao, Usuario.class);
		// Then

		assertEquals(HttpStatus.CREATED, resposta.getStatusCode());
		assertNotNull(resposta.getBody());
	}

	@Test
	@DisplayName("02 - Não deve cadastrar usuário duplicado")
	public void naoDeveCadastrarUsuarioDuplicado() {

		// Given
		Usuario usuario = TestBuilder.criarUsuario(null, "Larissa", "larissa@email.com.br", "12884678");
		// When
		usuarioService.cadastrarUsuario(usuario); // Cadastra o usuário pela primeira vez
		// Corpo da Requisição
		HttpEntity<Usuario> corpoRequisicao = new HttpEntity<Usuario>(usuario);

		// Enviar a Requisição

		ResponseEntity<Usuario> resposta = testRestTemplate.exchange(BASE_URL + "/cadastrar", HttpMethod.POST,
				corpoRequisicao, Usuario.class);
		// Then

		assertEquals(HttpStatus.BAD_REQUEST, resposta.getStatusCode());
		assertNull(resposta.getBody());
	}

	@Test
	@DisplayName("03 - Deve listar todos os usuários")
	public void deveListarTodosUsuario() {

		// Given
		usuarioService.cadastrarUsuario(TestBuilder.criarUsuario(null, "Tania Regina", "tania@email.com", "12345687"));
		usuarioService
				.cadastrarUsuario(TestBuilder.criarUsuario(null, "Joel Ramalho", "joelramalho@email.com", "123485687"));
		// When
		// Obter o Token
		String token = JwtHelper.obterToken(testRestTemplate, USUARIO, SENHA);

		// CABEÇALHO da Requisição
		HttpEntity<Void> cabecalhoRequisicao = JwtHelper.criarRequisicaoComToken(token);

		// Enviar a Requisição

		ResponseEntity<Usuario[]> resposta = testRestTemplate.exchange(BASE_URL + "/all", HttpMethod.GET,
				cabecalhoRequisicao, Usuario[].class);
		// Then

		assertEquals(HttpStatus.OK, resposta.getStatusCode());
		assertNotNull(resposta.getBody());
	}

	@Test
	@DisplayName("04 - Deve atualizar os dados do usuário com sucesso")
	public void deveAtualizarUsuario() {

		// Given
		// Objeto para fazer o cadastro

		Usuario usuario = TestBuilder.criarUsuario(null, "Jefferson", "jefferson@email.com.br", "12345678");

		// Cadastra o usuário e guarda os dados retornados em usuarioCadastrado
		Optional<Usuario> usuarioCadastrado = usuarioService.cadastrarUsuario(usuario);

		// preparar o objeto para atualizar os dados do usuário
		Usuario usuarioUpdate = TestBuilder.criarUsuario(usuarioCadastrado.get().getId(), "Jefferson Ramalho",
				"jefferson_ramalho@email.com.br", "A12345678");

		// When

		// Obter o Token
		String token = JwtHelper.obterToken(testRestTemplate, USUARIO, SENHA);

		// CABEÇALHO da Requisição
		HttpEntity<Usuario> cabecalhoRequisicao = JwtHelper.criarRequisicaoComToken(usuarioUpdate, token);

		// Enviar a Requisição

		ResponseEntity<Usuario> resposta = testRestTemplate.exchange(BASE_URL + "/atualizar", HttpMethod.PUT,
				cabecalhoRequisicao, Usuario.class);
		// Then

		assertEquals(HttpStatus.OK, resposta.getStatusCode());
		assertNotNull(resposta.getBody());
	}

	// listar por ID

	@Test
	@DisplayName("05 - Deve listar um usuário pelo ID")
	public void listarUsuarioPorId() {

		// Given
		Usuario usuario = TestBuilder.criarUsuario(null, "Juliana", "juliana@email.com.br", "12345678");
		Optional<Usuario> usuarioCadastrado = usuarioService.cadastrarUsuario(usuario);
		

		// When
		// Obter o Token
		String token = JwtHelper.obterToken(testRestTemplate, USUARIO, SENHA);

		// CABEÇALHO da Requisição
		HttpEntity<Void> cabecalhoRequisicao = JwtHelper.criarRequisicaoComToken(token);

		// Enviar a Requisição

		ResponseEntity<Usuario> resposta = testRestTemplate.exchange(BASE_URL + "/{id}", HttpMethod.GET,
				cabecalhoRequisicao, Usuario.class, usuarioCadastrado.get().getId());
		// Then

		assertEquals(HttpStatus.OK, resposta.getStatusCode());
		assertNotNull(resposta.getBody());
	}

}
