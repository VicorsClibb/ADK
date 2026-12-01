import java.util.ArrayList;
import java.util.Iterator;

public class RBHeurestik {
    //RB = rollbesättning


    Kattio io;

    int antalRoller;
    int antalScener;
    int antalActors;

    boolean[][] possibleActors;
    int[] antalMS;

    boolean[][] deladScen;

    void readRB(){

        antalRoller = io.getInt();
        antalScener = io.getInt();
        antalActors = io.getInt();

        possibleActors = new boolean[antalRoller + 1][antalActors + 1];
        antalMS = new int[antalRoller + 1]; //antal möjliga skådespelare

        deladScen = new boolean[antalRoller + 1][antalRoller + 1];
        

        for(int i = 1; i <= antalRoller; i++){
            antalMS[i] = io.getInt();
            
            int temp = antalMS[i];  

            for(int j = 0; j < temp; j++){
                possibleActors[i][io.getInt()] = true;
            }
        }

        
        for(int i = 0; i < antalScener; i++){
            int temp = io.getInt();

            int[] tempArray =  new int[temp];

            for(int j = 0; j < temp; j++){
                tempArray[j] = io.getInt();
            }

            for(int j = 0; j < temp; j++){

                for(int c = j + 1; c < temp; c++){

                    deladScen[tempArray[j]][tempArray[c]] = true; 
                    deladScen[tempArray[c]][tempArray[j]] = true; 
                }
                
            }
        }

        //funktions anrop till heuristiken

    }

    ArrayList<Integer>[]tilldeladeRoller; //till skådis
    tilldeladeRoller = new ArrayList[antalRoller + antalActors] // superskådisar n-1 stycken
    for(int i = 0; i <)


    public static void main(String[] args) {
        RBHeurestik heurestik = new RBHeurestik();

        heurestik.io = new Kattio(System.in, System.out);

        heurestik.readRB();

        heurestik.io.close();
    }

}
