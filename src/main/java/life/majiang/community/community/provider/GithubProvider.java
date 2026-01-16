package life.majiang.community.community.provider;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import life.majiang.community.community.dto.AccessTokenDTO;
import life.majiang.community.community.dto.GitUser;
import okhttp3.FormBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * 调用GitHub的OAuth2.0的access_token接口
 */
@Service  // 改为@Service注解，因为这是一个服务提供者类
public class GithubProvider {
    public String getAccessToken(AccessTokenDTO accessTokenDTO) {
        OkHttpClient client = new OkHttpClient();
        
        // 使用表单格式发送请求，而不是JSON
        RequestBody body = new FormBody.Builder()
                .add("client_id", accessTokenDTO.getClient_id())
                .add("client_secret", accessTokenDTO.getClient_secret())
                .add("code", accessTokenDTO.getCode())
                .add("redirect_uri", accessTokenDTO.getRedirect_uri())
                .add("state", accessTokenDTO.getState())
                .build();
                
        Request request = new Request.Builder()
                .url("https://github.com/login/oauth/access_token")
                .post(body)
                .build();
                
        try (Response response = client.newCall(request).execute()) {
            String responseBody = response.body().string();
            System.out.println("GitHub response: " + responseBody);
            
            // 解析表单格式的响应
            Map<String, String> map = parseFormResponse(responseBody);
            
            // 检查是否有错误
            if (map.containsKey("error")) {
                throw new RuntimeException("GitHub OAuth error: " + map.get("error") + 
                                           ", description: " + map.get("error_description"));
            }
            
            return map.get("access_token");
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 解析表单格式的响应字符串
     */
    private Map<String, String> parseFormResponse(String responseBody) {
        Map<String, String> map = new HashMap<>();
        String[] pairs = responseBody.split("&");
        for (String pair : pairs) {
            String[] keyValue = pair.split("=");
            if (keyValue.length == 2) {
                map.put(keyValue[0], keyValue[1]);
            }
        }
        return map;
    }

    /**
     * 获取用户信息
     * @param accessToken
     * @return
     */
    public GitUser getUser(String accessToken) {
        OkHttpClient client = new OkHttpClient();
        Request request = new Request.Builder()
                .url("https://api.github.com/user?access_token=" + accessToken)
                .build();
        try (Response response = client.newCall(request).execute()) {
            String json = response.body().string();
            System.out.println("GitHub user info: " + json);
            // 使用正确的GitUser类
            GitUser gitUser = JSON.parseObject(json, GitUser.class);
            return gitUser;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}