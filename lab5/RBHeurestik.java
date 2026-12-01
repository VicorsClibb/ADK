import java.util.ArrayList;
import java.util.Iterator;

public class RBHeurestik {
    //RB = rollbesättning


    Kattio io;

    int antalRoller;
    int antalScener;
    int antalActors;

    boolean[][] possibleActors; //[roll][actor]
    int[] antalMS;

    boolean[][] deladScen; //[roll][roll]

    boolean[][] tilldeladeRoller; //roller tilldelade till en actor i [actor][roll]
    int[] tilldeladActor; //actor som spelar en roll i

    int superCount = 0;

    void readRB(){

        antalRoller = io.getInt();
        antalScener = io.getInt();
        antalActors = io.getInt();

        possibleActors = new boolean[antalRoller + 1][antalActors + 1];
        antalMS = new int[antalRoller + 1]; //antal möjliga skådespelare

        deladScen = new boolean[antalRoller + 1][antalRoller + 1];

        tilldeladeRoller = new boolean[antalActors + antalRoller + 1][antalRoller + 1];
        tilldeladActor = new int[antalRoller + 1];
        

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

    }


    //Avgör om en roll kan giltigt tilldelas till en person i nuläget.
    //Får inte (och det borde aldrig behövas) anropas med en supreskådis
    boolean giltigTilldelning(int roll, int actor){

        if(possibleActors[roll][actor] == false){

            return false;

        }
        
        for(int i = 1; i <= antalRoller; i++){

            if(tilldeladeRoller[actor][i]){
                int harRoll = i;

                if(deladScen[roll][harRoll]){

                    return false;
                }
            }
        }
        
        if(actor == 1 || actor == 2){

            int andra = (actor == 1) ? 2 : 1;

            for(int i = 1; i <= antalRoller; i++){
                if(tilldeladeRoller[andra][i]){

                    int andraDivaRoll = i;

                    if(deladScen[roll][andraDivaRoll]){
                        return false;
                    }   
                }
            }

        }

        return true;
    }

    int[] tilldeladeRollerSuper = new int[antalRoller]; // superskådisars roller (index 0 = k+1)
    int antalSuper = 0;
    void tilldelaSuper(int roll){

        tilldeladeRollerSuper[antalSuper] = roll;
        antalSuper++;
    }

    //Tilldelar divorna roller baserat på villkoren:
    //r1 och r2 är olika roller
    //r1 och r2 är i olika scener
    static void tilldelaDivor() {
        
        for (int r1 = 1; r1 <= antalRoller; r1++) {
            if (!possibleActors[r1][1]) continue;          // diva 1 kan inte spela r1

            for (int r2 = 1; r2 <= antalRoller; r2++) {
                if (!possibleActors[r2][2]) continue;      // diva 2 kan inte spela r2

                if (r1 != r2 && !deladScen[r1][r2]) {
                    tilldeladeRoller[1][r1] = true;
                    tilldeladeRoller[2][r2] = true;
                    return;       
                }
            }
        }
    }
  

    public static void main(String[] args) {
        RBHeurestik heurestik = new RBHeurestik();

        heurestik.io = new Kattio(System.in, System.out);

        heurestik.readRB();

        heurestik.io.close();
    }


