package ch.uzh.ifi.seal.soprafs19.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import java.util.List;

@Entity
public class HEPHAESTUS extends God{
    @Id
    @GeneratedValue
    @JsonIgnore
    private Long id;

    @Column
    private String name = "HEPHAESTUS";

    public HEPHAESTUS(Player player){
        this.setPlayer(player);
    }

    public HEPHAESTUS(){}


    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }
}
