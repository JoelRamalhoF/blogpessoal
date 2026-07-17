package com.generation.blogpessoal.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.generation.blogpessoal.model.Postagem;
import com.generation.blogpessoal.repository.PostagemRepository;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/postagens")
@CrossOrigin(origins = "*", allowedHeaders = "*") // Tem que configurar o cross origins pois senão não irá funcionar na
													// nuvem, somente local
public class PostagemController {

	// injeta o metodo postagem
	@Autowired
	private PostagemRepository postagemRepository;

	@GetMapping
	public ResponseEntity<List<Postagem>> getdAll() {
		return ResponseEntity.ok(postagemRepository.findAll());

		// Faz o SELECT * FROM tb_postagens;
	}

	// --------------------------------------------------------------------------------------------
	// Mapeia requisições HTTP GET para a rota /{id},
	// onde {id} é um parâmetro de caminho passado na URL
	@GetMapping("/{id}")

	// Define um método que retorna uma ResponseEntity contendo uma Postagem.
	// @PathVariable indica que o valor de 'id' vem da parte variável da URL.
	public ResponseEntity<Postagem> getById(@PathVariable Long id) {

		// Chama o repositório para buscar uma Postagem pelo id.
		// findById(id) retorna um Optional<Postagem>.
		return postagemRepository.findById(id)

				// Se o Optional tiver valor (postagem encontrada),
				// o map transforma esse valor em uma resposta HTTP 200 OK com a postagem no
				// corpo.
				.map(resposta -> ResponseEntity.ok(resposta))

				// Se o Optional estiver vazio (não encontrou a postagem),
				// orElse retorna uma resposta HTTP 404 Not Found, sem corpo.
				.orElse(ResponseEntity.notFound().build());

		// SELECT * FROM tb_postagens WHERE id = ?
		// ------------------------------------------------------------------------------------------
	}
	// Consulta igual a de cima, porem procurando o titulo

	@GetMapping("/titulo/{titulo}")
	public ResponseEntity<List<Postagem>> getAllByTitulo(@PathVariable String titulo) {
		return ResponseEntity.ok(postagemRepository.findAllByTituloContainingIgnoreCase(titulo));
		// SELECT * FROM tb_postagens WHERE titulo LIKE "%?%";

	}

	// ----------------------------------------------------------------------------------------------------------
	// Define que este método responde a requisições HTTP do tipo POST
	@PostMapping

	// Método responsável por receber uma nova postagem no corpo da requisição
	// @Valid valida os dados da postagem conforme as regras definidas na entidade
	// @RequestBody indica que os dados virão no corpo da requisição em formato JSON
	public ResponseEntity<Postagem> post(@Valid @RequestBody Postagem postagem) {

		// Retorna uma resposta HTTP com status 201 CREATED,
		// indicando que um novo recurso foi criado com sucesso
		return ResponseEntity.status(HttpStatus.CREATED)

				// Define no corpo da resposta o objeto salvo no banco de dados
				// postagemRepository.save(postagem) salva a postagem e retorna o objeto
				// persistido
				.body(postagemRepository.save(postagem));

		// analogia do código no SQL = INSERT INTO tb_postagens(titulo, texto) VALUES
		// (?,?);

	}

	// -----------------------------------------------------------------------------------------------------------
	// Indica que este método irá tratar requisições HTTP do tipo PUT
	@PutMapping

	// Método responsável por atualizar uma postagem
	// @Valid valida os dados recebidos antes da atualização
	// @RequestBody indica que a postagem vem no corpo da requisição em JSON
	public ResponseEntity<Postagem> put(@Valid @RequestBody Postagem postagem) {

		// Verifica se já existe uma postagem com o mesmo ID no banco
		if (postagemRepository.existsById(postagem.getId()))

			// Se existir, salva os novos dados e retorna status 200 OK com a postagem
			// atualizada
			return ResponseEntity.ok(postagemRepository.save(postagem));

		// Comparação com SQL = UPDATE tb_postagens SET titulo = ?, texto = ? WHERE id =
		// ?

		// Se não encontrar a postagem, retorna status 404 Not Found
		return ResponseEntity.notFound().build();
	}

	// ---------------------------------------------------------------------------------------------------
	// Define que a resposta HTTP padrão deste método será 204 No Content
	@ResponseStatus(HttpStatus.NO_CONTENT)

	// Indica que este método responde a requisições HTTP DELETE na rota /{id}
	@DeleteMapping("/{id}")

	// Método responsável por excluir uma postagem pelo id
	public void delete(@PathVariable Long id) {

		// Busca a postagem no banco de dados pelo id informado
		Optional<Postagem> postagem = postagemRepository.findById(id);
		;

		// Verifica se a postagem não foi encontrada
		if (postagem.isEmpty())

			// Se não existir, lança uma exceção que retorna 404 Not Found
			throw new ResponseStatusException(HttpStatus.NOT_FOUND);

		// Se a postagem existir, remove ela do banco de dados
		postagemRepository.deleteById(id);

		// DELETE FROM tb_postagens WHERE id = ?;
	}
}
