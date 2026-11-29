package model;
import java.time.LocalDateTime;
import java.util.Random;

public class TiqueteRU{
    private String codigoUnico;
    private LocalDateTime dataEmissao;
    private EstadoTiquete status;


    public TiqueteRU(){
        //gera um numero alatorio de 0 a 999999; formata com zeros à esquerda para garantir 6 dígitos;
        //futuramente, adicionar verificação no BD para evitar geração de códigos iguais;
        this.codigoUnico = String.format("%06d", new Random().nextInt(1000000));

        this.dataEmissao = LocalDateTime.now();

        this.status = EstadoTiquete.ATIVO;
    }

    public void consumir(){
        this.status = EstadoTiquete.CONSUMIDO;
    }

}
    