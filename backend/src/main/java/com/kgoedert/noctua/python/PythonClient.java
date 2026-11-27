package com.kgoedert.noctua.python;

import java.net.http.HttpClient;

import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.multipart.MultipartFile;

import com.kgoedert.noctua.configuration.PythonProperties;
import com.kgoedert.noctua.python.model.GoodreadsImportResult;

@Service
public class PythonClient {
    private PythonProperties pythonProperties;

    private RestClient client;

    public PythonClient(PythonProperties pythonProperties, RestClient.Builder builder) {
        this.pythonProperties = pythonProperties;

        HttpClient httpClient = HttpClient.newBuilder()
                .version(HttpClient.Version.HTTP_1_1)
                .build();

        this.client = builder
                .requestFactory(new JdkClientHttpRequestFactory(httpClient))
                .baseUrl(this.pythonProperties.baseUrl())
                .defaultHeader("Authorization", "Bearer " + this.pythonProperties.authToken())
                .build();
    }

    public GoodreadsImportResult importGoodreadsData(MultipartFile data) {
        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();

        body.add("goodreads_file", data.getResource());

        return this.client.post()
                .uri("/import-goodreads-data")
                .contentType(MediaType.MULTIPART_FORM_DATA).body(body).retrieve().body(GoodreadsImportResult.class);
    }

}
