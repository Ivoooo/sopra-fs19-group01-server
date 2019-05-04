package ch.uzh.ifi.seal.soprafs19.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import java.util.List;

@Entity
public class PAN extends God {
    @Id
    @GeneratedValue
    @JsonIgnore
    private Long id;

    @Column
    private String name = "PAN";

    public PAN(Player player){
        this.setPlayer(player);
    }

    public PAN(){}

    @Override
    public Long getId(){
        return this.id;
    }

    @Override
    public String getName() {return name;}



}
