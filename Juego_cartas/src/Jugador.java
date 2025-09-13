import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import javax.swing.JPanel;

public class Jugador {

    private final int TOTAL_CARTAS = 10;
    private final int MARGEN = 10;
    private final int DISTANCIA = 40;
    private Carta[] cartas = new Carta[TOTAL_CARTAS];
    private Random r = new Random();

    public void repartir() {
        for (int i = 0; i < TOTAL_CARTAS; i++) {
            cartas[i] = new Carta(r);
        }
    }

    public void mostrar(JPanel pnl) {
        pnl.removeAll();
        int posicion = MARGEN + TOTAL_CARTAS * DISTANCIA;
        for (int i = 0; i < TOTAL_CARTAS; i++) {
            cartas[i].mostrar(pnl, posicion, MARGEN);
            posicion -= DISTANCIA;
        }
        pnl.repaint();
    }

    public String getGrupos() {
        StringBuilder resultado = new StringBuilder();
        String grupos = detectarGrupos();
        String escaleras = detectarEscaleras(); // Corregido: era "detetctarEscaleras"
        int puntaje = calcularPuntaje();
        
        if(grupos.isEmpty() && escaleras.isEmpty()){
            resultado.append("No se encontraron grupos ni escaleras\n");
        } else {
            if(!grupos.isEmpty()){
                resultado.append("GRUPOS ENCONTRADOS:\n").append(grupos);
            }
            if(!escaleras.isEmpty()){
                resultado.append("ESCALERAS ENCONTRADAS:\n").append(escaleras);
            }
        }
        resultado.append("\nPUNTAJE: ").append(puntaje).append(" puntos");
        return resultado.toString();
    }

    private String detectarGrupos(){
        StringBuilder resultado = new StringBuilder();
        int[] contadores = new int[13];
        for(Carta carta : cartas){
            contadores[carta.getNombre().ordinal()]++;
        }

        Boolean hayGrupos = false;
        for(int i = 0; i < contadores.length; i++){
            if(contadores[i] >= 2){
                hayGrupos = true;
                resultado.append("- ")
                         .append(Grupo.values()[contadores[i]])
                         .append(" de ")  
                         .append(NombreCarta.values()[i])
                         .append("\n");
            }
        }
        return hayGrupos ? resultado.toString() : "";
    }

    private String detectarEscaleras(){ // Corregido: era "detetctarEscaleras"
        StringBuilder resultado = new StringBuilder(); // Corregido: faltaba "new"
        List<Carta>[] cartasPorPinta = new List[4];
        for(int i = 0; i < 4; i++){
            cartasPorPinta[i] = new ArrayList<>();
        }
        for(Carta carta : cartas){
            cartasPorPinta[carta.getPinta().ordinal()].add(carta);
        }
        for(int p = 0; p < 4; p++){
            if(cartasPorPinta[p].size() >= 3){
                List<String> escalerasEncontradas = buscarEscalerasPorPinta(cartasPorPinta[p], Pinta.values()[p]);
                for(String escalera : escalerasEncontradas){
                    resultado.append("- ").append(escalera).append("\n");
                }
            }
        }
        return resultado.toString();
    }

    private List<String> buscarEscalerasPorPinta(List<Carta> cartasPinta, Pinta pinta){
        List<String> escaleras = new ArrayList<>();
        int[] valores = new int[cartasPinta.size()];
        for(int i = 0; i < cartasPinta.size(); i++){
            valores[i] = cartasPinta.get(i).getNombre().ordinal();
        }
        Arrays.sort(valores);

        int inicio = 0;
        while(inicio < valores.length){
            int fin = inicio;
            while(fin + 1 < valores.length && valores[fin + 1] == valores[fin] + 1){ // Corregido: era "=" en lugar de "=="
                fin++;
            }
            if(fin - inicio + 1 >= 3){
                StringBuilder escalera = new StringBuilder();
                escalera.append("Escalera de ").append(pinta).append(": ");
                for(int i = inicio; i <= fin; i++){
                    if(i > inicio) escalera.append(", ");
                    escalera.append(NombreCarta.values()[valores[i]]);
                }
                escalera.append(" (").append(fin - inicio + 1).append(" cartas)");
                escaleras.add(escalera.toString());
            }
            inicio = fin + 1;
        }
        return escaleras;
    }

    private int calcularPuntaje(){
        boolean[] cartasEnFigura = new boolean[TOTAL_CARTAS]; // Corregido: era "cartasEnfigura"
        marcarCartasEnGrupos(cartasEnFigura);
        marcarCartasEnEscaleras(cartasEnFigura);

        int puntaje = 0;
        for(int i = 0; i < TOTAL_CARTAS; i++){
            if(!cartasEnFigura[i]){
                puntaje += obtenerValorCarta(cartas[i]);
            }
        }
        return puntaje;
    }

    private void marcarCartasEnGrupos(boolean[] cartasEnFigura){
        int[] contadores = new int[13];
        for(Carta carta : cartas){ // Corregido: era "carta : carta"
            contadores[carta.getNombre().ordinal()]++;
        }
        for(int i = 0; i < TOTAL_CARTAS; i++){
            NombreCarta nombre = cartas[i].getNombre();
            if(contadores[nombre.ordinal()] >= 2){
                cartasEnFigura[i] = true;
            }
        }
    }

    private void marcarCartasEnEscaleras(boolean[] cartasEnFigura){
        List<Integer>[] indicesPorPinta = new List[4];
        for(int i = 0; i < 4; i++){
            indicesPorPinta[i] = new ArrayList<>();
        }
        for(int i = 0; i < TOTAL_CARTAS; i++){
            indicesPorPinta[cartas[i].getPinta().ordinal()].add(i);
        }
        for(int p = 0; p < 4; p++){
            if(indicesPorPinta[p].size() >= 3){
                marcarEscalerasEnPinta(indicesPorPinta[p], cartasEnFigura);
            }
        }
    }

    private void marcarEscalerasEnPinta(List<Integer> indices, boolean[] cartasEnFigura){
        indices.sort((i1, i2) -> Integer.compare(
            cartas[i1].getNombre().ordinal(),
            cartas[i2].getNombre().ordinal()
        ));

        int inicio = 0;
        while(inicio < indices.size()){
            int fin = inicio;

            while(fin + 1 < indices.size() &&
                cartas[indices.get(fin + 1)].getNombre().ordinal() == // Corregido: era "=" en lugar de "=="
                cartas[indices.get(fin)].getNombre().ordinal() + 1){
                fin++;
            }
            if(fin - inicio + 1 >= 3){
                for(int i = inicio; i <= fin; i++){
                    cartasEnFigura[indices.get(i)] = true;
                }
            }
            inicio = fin + 1;
        }
    }

    private int obtenerValorCarta(Carta carta){
        NombreCarta nombre = carta.getNombre();
        switch(nombre){
            case AS: return 10;
            case DOS: return 2;
            case TRES: return 3;
            case CUATRO: return 4;
            case CINCO: return 5;
            case SEIS: return 6;
            case SIETE: return 7;
            case OCHO: return 8;
            case NUEVE: return 9;
            case DIEZ: return 10;
            case JACK: return 10;
            case QUEEN: return 10;
            case KING: return 10;
            default: return 0;
        }
    }
}