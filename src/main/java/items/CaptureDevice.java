package items;
import entities.*;

public class CaptureDevice extends Item {

    //ATTRIBUTES
    protected double catchRate;

    //CONSTRUCTOR
    public CaptureDevice(String id, String name, String description, double catchRate){
        super(id, name, description);
        this.catchRate = catchRate;
    }

    //METHODS

        //GETTER
        public double getCatchRate(){
            return this.catchRate;
        }

        //SETTER
        public void setCatchRate(double catchRate){
            this.catchRate = catchRate;
        }

        //METHODS

        @Override
        public void use(AlterMonCreature target){
            System.out.println("Tu lances " + name + " avec un taux de capture de " + (catchRate*100) + "%");
        }   
}
