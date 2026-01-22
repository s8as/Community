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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * 调用GitHub的OAuth2.0的access_token接口
 */
@Service
public class GithubProvider {
    private static final Logger logger = LoggerFactory.getLogger(GithubProvider.class);
    
    // 增加超时时间并添加重试机制
    private final OkHttpClient client = new OkHttpClient.Builder()
            .connectTimeout(60, TimeUnit.SECONDS) // 增加连接超时到60秒
            .readTimeout(60, TimeUnit.SECONDS)    // 增加读取超时到60秒
            .writeTimeout(60, TimeUnit.SECONDS)   // 增加写入超时到60秒
            .build();

    public String getAccessToken(AccessTokenDTO accessTokenDTO) {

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
                .header("Accept", "application/json")
                .build();
                
        try (Response response = client.newCall(request).execute()) {
            String responseBody = response.body().string();
            logger.info("GitHub access token response: {}", responseBody);
            
            try {
                JSONObject jsonObject = JSON.parseObject(responseBody);
                if (jsonObject.containsKey("error")) {
                    throw new RuntimeException("GitHub OAuth error: " + jsonObject.getString("error") + 
                                               ", description: " + jsonObject.getString("error_description"));
                }
                return jsonObject.getString("access_token");
            } catch (Exception e) {
                logger.warn("Failed to parse JSON response, trying form format: {}", e.getMessage());
                Map<String, String> map = parseFormResponse(responseBody);
                
                if (map.containsKey("error")) {
                    throw new RuntimeException("GitHub OAuth error: " + map.get("error") + 
                                               ", description: " + map.get("error_description"));
                }
                
                return map.get("access_token");
            }
        } catch (IOException e) {
            logger.error("IOException during GitHub access token request: {}", e.getMessage(), e);
            throw new RuntimeException("获取GitHub访问令牌失败，请检查网络连接或稍后重试", e);
        }
    }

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

    public GitUser  getUser(String accessToken) {
        Request request = new Request.Builder()
                .url("https://api.github.com/user")
                .header("Accept", "application/json")
                .header("Authorization", "token " + accessToken)
                .build();
        
        try (Response response = client.newCall(request).execute()) {
            String json = response.body().string();
            logger.info("GitHub API Status: {}", response.code());
            logger.info("GitHub user info raw response: {}", json);
            
            GitUser gitUser = JSON.parseObject(json, GitUser.class);
            logger.info("Parsed GitUser: id={}, name={}, avatar_url={}", 
                       gitUser.getId(), gitUser.getName(), gitUser.getAvatarUrl());
            return gitUser;
        } catch (IOException e) {
            logger.error("GitHub API error: {}", e.getMessage(), e);
            throw new RuntimeException("获取GitHub用户信息失败", e);
        }
    }
}