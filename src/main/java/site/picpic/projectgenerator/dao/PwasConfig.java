package site.picpic.projectgenerator.dao;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
@NoArgsConstructor
@Data
@ToString
public class PwasConfig {
    @Value("${pwas.baseurl}")
    private String BaseUrl;

    @Value("${pwas.imagebaseurl}")
    private String imageBaseUrl;
}
