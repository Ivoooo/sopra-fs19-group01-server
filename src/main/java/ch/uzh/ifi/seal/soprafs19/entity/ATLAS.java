package ch.uzh.ifi.seal.soprafs19.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import java.util.ArrayList;
import java.util.List;

@Entity
public class ATLAS extends God{

    @Id
    @GeneratedValue
    @JsonIgnore
    private Long id;

    @Column
    private String name = "ATLAS";

    public ATLAS(Player player){
        this.setPlayer(player);
    }

    public ATLAS(){}

    @Override
    public Long getId(){
        return this.id;
    }
    @Override
    public String getName(){
        return this.name;
    }
}
