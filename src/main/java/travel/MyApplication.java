package travel;

import org.apache.catalina.Server;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.web.servlet.ServletComponentScan;
import org.springframework.context.annotation.Bean;
import org.springframework.data.relational.core.mapping.event.BeforeConvertCallback;
import travel.entity.Invitation;
import travel.entity.Participant;
import travel.entity.User;
import travel.obs.ObsClient;

import java.util.Random;
import java.util.UUID;

@ServletComponentScan
@SpringBootApplication
public class MyApplication {
    public static void main(String[] args){
        SpringApplication.run(MyApplication.class, args);
    }
    @Bean
    BeforeConvertCallback<User> beforeConvertCallbackUser(){
        return entity -> {
            entity.setId(UUID.randomUUID().toString());
            return entity;
        };
    }
    @Bean
    BeforeConvertCallback<Invitation> beforeConvertCallbackInvitation(){
        return entity -> {
            entity.setId(UUID.randomUUID().toString());
            return entity;
        };
    }
    @Bean
    BeforeConvertCallback<Participant> beforeConvertCallbackParticipant(){
        Random rand = new Random();
        return entity -> {
            entity.setId(String.valueOf(rand.nextInt(90) + 10));
            return entity;
        };
    }
@Bean
    public ObsClient obsClient()
{
    return new ObsClient("cici-4405");
}



}
