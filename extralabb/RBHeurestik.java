import java.util.Arrays;
import java.util.Random;

public class RBHeurestik {
    //RB = rollbesättning


    Kattio io;

    int antalRoller;
    int antalScener;
    int antalActors;

    boolean[][] possibleActors; //[roll][actor]
    int[] antalMS; //antal möjliga skådespelare

    boolean[][] deladScen; //[roll][roll]

    boolean[][] tilldeladeRoller; //roller tilldelade till en actor i [actor][roll]
    int[] tilldeladActor; //actor som spelar en roll i

    int[] antalTilldeladeRoller; //antal tilldelade roller till en actor i

    Integer[] sorterad; 

    int max = Integer.MAX_VALUE;

    Random random = new Random();

    boolean[] provadActorFlytta;

    void readRB(){

        antalRoller = io.getInt();
        antalScener = io.getInt();
        antalActors = io.getInt();

        possibleActors = new boolean[antalRoller + 1][antalActors + 1];
        antalMS = new int[antalRoller + 1]; //antal möjliga skådespelare

        deladScen = new boolean[antalRoller + 1][antalRoller + 1];

        tilldeladeRoller = new boolean[antalActors + antalRoller + 1][antalRoller + 1];
        tilldeladActor = new int[antalRoller + 1];

        antalTilldeladeRoller = new int[antalActors + antalRoller + 1];

        //Extralabb
        provadActorFlytta = new boolean[antalActors + antalRoller + 1];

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

    //Avgör om en roll kan giltigt tilldelas till en person i nuläget.
    //Får inte (och det borde aldrig behövas) anropas med en supreskådis
    boolean giltigTilldelning(int roll, int actor){

        if(possibleActors[roll][actor] == false){

            return false;

        }
        
        //Kontrollerar att given roll inte är i samma scen som en annan
        //roll actor innehar.
        for(int i = 1; i <= antalRoller; i++){

            if(tilldeladeRoller[actor][i]){
                int harRoll = i;

                if(deladScen[roll][harRoll]){

                    return false;
                }
            }
        }
        
        //Om given skådis är en diva kontrollerar den att rollen inte delar
        //scen med den andra divan.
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

    //Tilldelar actor roll, ger rollen sin actor.
    void tilldela(int roll, int actor){
        tilldeladeRoller[actor][roll] = true;

        tilldeladActor[roll] = actor;

        antalTilldeladeRoller[actor]++;
    }

    //Tilldelar divorna roller baserat på villkoren:
    //r1 och r2 är olika roller
    //r1 och r2 är i olika scener
    void tilldelaDivor() {
        
        for (int r1 = 1; r1 <= antalRoller; r1++) {
            if (!possibleActors[r1][1]) continue;          // diva 1 kan inte spela r1

            for (int r2 = 1; r2 <= antalRoller; r2++) {
                if (!possibleActors[r2][2]) continue;      // diva 2 kan inte spela r2

                if (r1 != r2 && !deladScen[r1][r2]) {
                    tilldela(r1, 1);
                    tilldela(r2, 2);
                    return;       
                }
            }
        }
    }

    int antalSuper = 0;
    void tilldelaSuper(int roll){

        antalSuper++;
        int superID = antalActors + antalSuper;

        tilldela(roll, superID);

    }
    
    //Sorterar lisa med roll id efter de som har minst antal kandidater
    void sortera(){
        sorterad = new Integer[antalRoller];

        for(int i = 0; i < antalRoller; i++){
            sorterad[i] = i + 1;
        }

        Arrays.sort(sorterad, (a, b) -> antalMS[a] - antalMS[b]);
    }

    //Maxsökning för att finna skådis med flest roller i nutid
    int chooseActor(boolean[] provad){

        int choice = -1;

        int prevMaxTilldelade = -1;

        for(int i = 1; i <= antalActors; i++){

            if(provad[i]){
                continue;
            }

            if(antalTilldeladeRoller[i] > prevMaxTilldelade){
                
                choice = i;
                prevMaxTilldelade = antalTilldeladeRoller[i];
            }
        }

        return choice;
    }

    void heurestik(){
        tilldelaDivor();

        //sortera

        //Kollar på rollen med minst möjliga skådisar
        for (int roll : sorterad) {
            if(tilldeladActor[roll] != 0){
                continue;
            }

            boolean placerad = false;

            boolean[] provad = new boolean[antalActors + 1];

            while(!placerad){
                int choice = chooseActor(provad); //hämtar skådis med flest roller (atm)

                if (choice == -1){
                    break;
                }

                provad[choice] = true;

                if(giltigTilldelning(roll, choice)){
                    tilldela(roll, choice);

                    placerad = true;
                }
            }

            if(!placerad){
                tilldelaSuper(roll);
            }
        }
    }

    void writeRB(){

        int antalActorsMedRoller = 0;
        
        for (int i = 1; i <= antalActors + antalSuper; i++){
            if(antalTilldeladeRoller[i] > 0){
                antalActorsMedRoller++;
            }
        }

        io.println(antalActorsMedRoller);

        for(int i = 1; i <= antalActors + antalSuper; i++){

            if(antalTilldeladeRoller[i] == 0){
                continue;
            }

            io.print(i + " " + antalTilldeladeRoller[i]);

            for(int j = 1; j <= antalRoller; j++){
                if(tilldeladeRoller[i][j]){
                    io.print(" " + j);
                }
            }
            io.println();
        }
    }

    void taBortRoll(int roll, int actor){
        tilldeladeRoller[actor][roll] = false;

        tilldeladActor[roll] = 0;

        antalTilldeladeRoller[actor]--;
    }


    int chooseActorMin(boolean [] provad){

        int choice = -1;

        int prevMinTilldelade = max;

        for(int i = 1; i <= antalActors + antalSuper; i++){

            if(provad[i]){
                continue;
            }
            //Skippa de som har 0 roller
            if(antalTilldeladeRoller[i] == 0){
                continue;
            }  
            
            //Skippa divor med endast en roll
            if(antalTilldeladeRoller[i] == 1 && (i == 1 || i == 2)){
                continue;
            }

            if(antalTilldeladeRoller[i] < prevMinTilldelade){
                
                choice = i;
                prevMinTilldelade = antalTilldeladeRoller[i];
            }
        }
        return choice;
    }

    int chooseRandom(int actor){
        int k = random.nextInt(antalTilldeladeRoller[actor]);
        
        for(int i = 1; i <= antalRoller; i++){

            if(tilldeladeRoller[actor][i]){
                if(k == 0){
                    return i;
                }

                k--;
            }
        }
        return -1;
    }

    //
    boolean localSearch(){
        //välj skådespelare med minst antal roller
        boolean[] provadActorTilldela = new boolean[antalActors + antalRoller + 1];

        int choice = chooseActorMin(provadActorFlytta);

        if(choice == -1){
            return false;
        }

        provadActorFlytta[choice] = true;
        provadActorTilldela[choice] = true;
        
        //välj random av de rollerna

        int randomRoll = chooseRandom(choice);


        
        //ta bort den
        taBortRoll(randomRoll, choice);
        //tilldela den till skådespelaren med flest roller som det är giltigt att göra till (försök tills hitta)

        for(int i = 1; i <= antalRoller; i++){

            int tilldela = chooseActor(provadActorTilldela);

            if(tilldela == -1 || antalTilldeladeRoller[tilldela] == 0){
                break;
            }   

            provadActorTilldela[tilldela] = true;

            if(giltigTilldelning(randomRoll, tilldela)){
                tilldela(randomRoll, tilldela);

                break;
            }
        }

        if(tilldeladActor[randomRoll] == 0){
            tilldela(randomRoll, choice);

            return false;
        }else{

            Arrays.fill(provadActorFlytta, false);

            return true;
        }
    }


    public static void main(String[] args) {
        long maxTid = System.nanoTime() + 1800000000L;

        RBHeurestik heurestik = new RBHeurestik();

        heurestik.io = new Kattio(System.in, System.out);

        heurestik.readRB();

        heurestik.sortera();
        
        heurestik.heurestik();

        
        while(System.nanoTime() < maxTid){
            heurestik.localSearch();
        }

        heurestik.writeRB();

        heurestik.io.close();
    }
}

