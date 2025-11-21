package vault;
import java.util.Date;

class Audit{
    String action;
    Date dateOfAction;
    int id;
    Audit(String action,Date date,int id){
        this.action=action;
        dateOfAction=date;
        this.id=id;
    }
    void display(){
        System.out.println(action+" at "+dateOfAction+" by "+id);
    }
}