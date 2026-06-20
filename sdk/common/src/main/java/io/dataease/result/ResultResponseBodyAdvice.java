package io.dataease.result;

import io.dataease.i18n.I18n;
import io.dataease.i18n.Translator;
import io.dataease.utils.DeReflectUtil;
import io.dataease.utils.JsonUtil;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.core.MethodParameter;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.converter.StringHttpMessageConverter;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;

import java.lang.reflect.Method;
import org.springframework.util.ReflectionUtils;

@RestControllerAdvice(value = {"io.dataease"})
public class ResultResponseBodyAdvice implements ResponseBodyAdvice<Object> {

    @Override
    public boolean supports(MethodParameter methodParameter, Class<? extends HttpMessageConverter<?>> converterType) {
        return MappingJackson2HttpMessageConverter.class.isAssignableFrom(converterType) || StringHttpMessageConverter.class.isAssignableFrom(converterType);
    }

    @Override
    public Object beforeBodyWrite(Object o, MethodParameter methodParameter, MediaType mediaType, Class<? extends HttpMessageConverter<?>> converterType, ServerHttpRequest serverHttpRequest, ServerHttpResponse serverHttpResponse) {
        /* 经测试无效，后改为在 XpackShareProxyVO 中手写 isInIframeError() 返回false
        try {
            // 强行置为false
            //ReflectionUtils.invokeMethod(DeReflectUtil.findMethod(o.getClass(), "setInIframeError"), o, false);
            // 强行置为false - 先取data字段
            Object data = o;
            if (o instanceof ResultMessage) {
                Method getDataMethod = o.getClass().getMethod("getData");
                data = getDataMethod.invoke(o);
            }
            if (data != null) {
                Method setMethod = DeReflectUtil.findMethod(data.getClass(), "setInIframeError");
                if (setMethod != null) {
                    ReflectionUtils.invokeMethod(setMethod, data, false);
                }
            }
        } catch (Exception e) {
        }
        */
        // 处理空值
        if (o == null && StringHttpMessageConverter.class.isAssignableFrom(converterType)) {
            return null;
        }
        //if true, need to translate
        if (methodParameter.hasMethodAnnotation(I18n.class)) {
            o = translate(o);
        }

        if (ObjectUtils.isNotEmpty(mediaType) && MediaType.APPLICATION_XML_VALUE.equals(mediaType.toString())) {
            return o;
        }

        if (!(o instanceof ResultMessage)) {
            ResultMessage resultMessage = ResultMessage.success(o);
            if (o instanceof String) {
                return JsonUtil.toJSONString(resultMessage);
            }
            return resultMessage;
        }
        return o;
    }


    // i18n
    private Object translate(Object obj) {
        return Translator.translateObject(obj);
    }


}
