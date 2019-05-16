package ch.uzh.ifi.seal.soprafs19.entity;
import com.fasterxml.jackson.annotation.JsonIgnore;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;

@Entity
public class BASICGOD extends God{

    @Id
    @GeneratedValue
    @JsonIgnore
    private Long id;

    @Column
    private String name = "BASICGOD";

    public BASICGOD(Player player){
        this.setPlayer(player);
    }

    public BASICGOD(){}

    @Override
    public Long getId(){
        return this.id;
    }
    @Override
    public String getName(){
        return this.name;
    }
}
