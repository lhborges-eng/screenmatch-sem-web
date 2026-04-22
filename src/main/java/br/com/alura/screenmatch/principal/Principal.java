package br.com.alura.screenmatch.principal;

import br.com.alura.screenmatch.model.Episodio;
import br.com.alura.screenmatch.model.Episodios;
import br.com.alura.screenmatch.model.Serie;
import br.com.alura.screenmatch.model.Temporada;
import br.com.alura.screenmatch.service.ConsumoApi;
import br.com.alura.screenmatch.service.ConverteDados;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collector;
import java.util.stream.Collectors;

public class Principal {
    private Scanner leitura = new Scanner(System.in);
    private ConsumoApi consumoApi = new ConsumoApi();
    private ConverteDados conversor = new ConverteDados();

    private final String ENDERECO = "https://www.omdbapi.com/?t=";
    private final String API_KEY = "&apikey=1b43901d";

    public void exibeMenu(){
        System.out.println("Digite o nome da Série para busca:");
        var nomeSerie = leitura.nextLine();
        var json = consumoApi.obterDados(ENDERECO + nomeSerie.replace(" ", "+") + API_KEY);
        Serie dadosSe = conversor.obterDados(json, Serie.class);
        System.out.println(dadosSe);
        List<Temporada> temporadas = new ArrayList<>();

		for (int i = 1; i <= dadosSe.totalTemporadas(); i++) {
			json = consumoApi.obterDados(ENDERECO + nomeSerie.replace(" ", "+") + "&season=" + i + API_KEY);
			Temporada dadosTe = conversor.obterDados(json, Temporada.class);
			temporadas.add(dadosTe);
		}
		temporadas.forEach(System.out::println);

//        for (int i = 0; i < dadosSe.totalTemporadas(); i++) {
//            List<Episodio> episodioTemp = temporadas.get(i).episodios();
//            for (int j = 0; j < episodioTemp.size(); j++) {
//                System.out.println(episodioTemp.get(j).titulo());
//            }
//        }
        temporadas.forEach(t -> t.episodios().forEach(e -> System.out.println(e.titulo())));
        List<Episodio> dadosEpisodios = temporadas.stream()
                .flatMap(t -> t.episodios().stream())
                .collect(Collectors.toList());
//        System.out.println("\n Top 5 Melhores Episodios");
//        dadosEpisodios.stream()
//                        .filter(e -> !e.avaliacao().equalsIgnoreCase("N/A"))
//                        .peek(e -> System.out.println("Primeiro Filtro(N/A) " + e))
//                        .sorted(Comparator.comparing(Episodio::avaliacao).reversed())
//                        .peek(e -> System.out.println("Ordenação " + e))
//                        .limit(5)
//                        .peek(e -> System.out.println("Limite " + e))
//                        .map(e -> e.titulo().toUpperCase())
//                        .peek(e -> System.out.println("Mapeamento " + e))
//                        .forEach(System.out::println);

        List<Episodios> episodios = temporadas.stream()
                .flatMap(t -> t.episodios().stream()
                .map(d -> new Episodios(t.numero(), d))
                ).collect(Collectors.toList());
            episodios.forEach(System.out::println);

        System.out.println("Digite um trecho do titulo do episodio");

            var trechoTitulo = leitura.nextLine();
        Optional<Episodios> episodioBusca = episodios.stream()
                .filter(e -> e.getTitulo().toLowerCase().contains(trechoTitulo.toLowerCase()))
                .findFirst();
        if (episodioBusca.isPresent()){
            System.out.println("Episodio encontrado!");
            System.out.println("Temporada: " + episodioBusca.get().getTemporada());
        } else {
            System.out.println("Episodio não encontrado!");
        }
//
//        System.out.println("A partir de que ano você deseja ver os episódios?");
//        var ano = leitura.nextInt();
//        leitura.nextLine();
//
//        LocalDate dataBusca = LocalDate.of(ano, 1, 1);
//
//        DateTimeFormatter formatador = DateTimeFormatter.ofPattern("dd/MM/yyyy");
//
//        episodios.stream()
//                .filter(e -> e.getDataDelancamento() != null && e.getDataDelancamento().isAfter(dataBusca))
//                .forEach(e -> System.out.println(
//                        "Temporada: "+ e.getTemporada() +
//                                ", Episodio: " + e.getTitulo() +
//                                ", Data de Lançamento: " + e.getDataDelancamento().format(formatador)
//                ));
    }
}
