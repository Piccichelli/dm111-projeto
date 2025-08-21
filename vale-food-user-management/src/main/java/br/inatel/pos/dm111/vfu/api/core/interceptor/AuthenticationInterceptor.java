package br.inatel.pos.dm111.vfu.api.core.interceptor;

import br.inatel.pos.dm111.vfu.api.core.ApiException;
import br.inatel.pos.dm111.vfu.api.core.AppErrorCode;
import br.inatel.pos.dm111.vfu.persistance.user.User;
import br.inatel.pos.dm111.vfu.persistance.user.UserRepository;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.impl.DefaultJws;
import io.jsonwebtoken.lang.Strings;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ExecutionException;

@Component
public class AuthenticationInterceptor implements HandlerInterceptor {

    private static final Logger log = LoggerFactory.getLogger(AuthenticationInterceptor.class);

    @Value("${vale-food.jwt.custom.issuer}")
    private String tokenIssuer;

    private final JwtParser jwtParser;
    private final UserRepository userRepository;

    public AuthenticationInterceptor(JwtParser jwtParser, UserRepository userRepository) {
        this.jwtParser = jwtParser;
        this.userRepository = userRepository;
    }

    //USERS
    //CREATE - JWT auth not required
    //UPDATE, DELETE, READ - Protected Api

    //RESTAURANTS
    //CREATE, UPDATE, DELETE, READ - Protected Api


    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        var method = request.getMethod();
        var uri = request.getRequestURI();

        if(!isJwtAuthRequired(method, uri)) return true;

        var token = request.getHeader("Token");
        if(!Strings.hasText(token)) {
            token = request.getHeader("token");
        }

        if(!Strings.hasText(token)) {
            log.info("JWT token was not provided.");
            throw new ApiException(AppErrorCode.INVALID_USER_CREDENTIALS);
        }

        try {
            var jwt = (DefaultJws) jwtParser.parse(token);
            var payloadClaims = (Map<String, String>)jwt.getPayload();
            var issuer = payloadClaims.get("iss");
            var subject = payloadClaims.get("sub");
            var role = payloadClaims.get("role");

            var appJwtToken = new AppJwtToken(issuer, subject, role, method, uri);

            authenticateRequest(appJwtToken);

            return true;

        } catch (JwtException e) {
            log.error("Failure to validate the JWT token.", e);
            throw new ApiException(AppErrorCode.INVALID_USER_CREDENTIALS);
        }
    }

    @Override
    public void postHandle(HttpServletRequest request, HttpServletResponse response, Object handler, ModelAndView modelAndView) throws Exception {
        log.debug("Request was processed successfully");
    }


    //funções auxiliares
    private boolean isJwtAuthRequired(String method, String uri) {
        if(uri.equals("/valefood/users") && method.equals(HttpMethod.POST.name())) {
            return false;
        }
        return true;
    }

    private void authenticateRequest(AppJwtToken appJwtToken) throws ApiException {
        if(!tokenIssuer.equals(appJwtToken.issuer())) {
            log.info("Provided token issuer is not valid");
            throw new ApiException(AppErrorCode.INVALID_USER_CREDENTIALS);
        }

        var user = retrieveUserByEmail(appJwtToken.subject()).orElseThrow(() -> {
            log.info("User was not found for the provided token");
            return new ApiException(AppErrorCode.INVALID_USER_CREDENTIALS);
        });

        if(!appJwtToken.role().equals(user.type().name())) {
            log.info("User type is invalid for the provided token role.");
            throw new ApiException(AppErrorCode.INVALID_USER_CREDENTIALS);
        }

        if(appJwtToken.uri().startsWith("/valefood/users/")) {
            var splitUri = appJwtToken.uri().split("/");
            var pathUserId = splitUri[splitUri.length-1];
            if(!user.id().equals(pathUserId) && !pathUserId.equals("users")) {
                log.info("User provided didn't match to the user id" +
                        " userId: {}" +
                        " pathUserId: {}", user.id(), pathUserId);
                throw new ApiException(AppErrorCode.INVALID_USER_CREDENTIALS);
            }
        }
    }

    private Optional<User> retrieveUserByEmail(String email) throws ApiException {
        try {
            return userRepository.getByEmail(email);
        } catch (ExecutionException | InterruptedException e) {
            log.error("Failed to read an user from DB by email.", e);
            throw new ApiException(AppErrorCode.INTERNAL_DATABASE_COMMUNICATION_ERROR);
        }
    }
}
