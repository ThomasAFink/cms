package io.github.thomasa.refarchcms.backend.configuration.filter.nfcconverter;

import jakarta.servlet.ServletException;
import jakarta.servlet.ServletInputStream;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import jakarta.servlet.http.Part;
import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.StringReader;
import java.net.URLDecoder;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Enumeration;
import java.util.List;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;

/// Wrapper for [HttpServletRequest] that performs NFC conversion.
///
/// @see java.text.Normalizer
@Slf4j
public class NfcRequest extends HttpServletRequestWrapper implements HttpServletRequest {

    private static final JsonMapper JSON_MAPPER = JsonMapper.builder().build();

    private Map<String, String[]> params;

    private Cookie[] cookies;

    private Map<String, List<String>> headers;

    public NfcRequest(final HttpServletRequest request) {
        super(request);
    }

    private void convert() {
        if (params != null) {
            return;
        }
        this.params = NfcHelper.nfcConverter(getRequest().getParameterMap());
        this.cookies = NfcHelper.nfcConverter(getOriginalRequest().getCookies());
        this.headers = NfcHelper.nfcConverterForHeadersFromOriginalRequest(getOriginalRequest());
    }

    @Override
    public Cookie[] getCookies() {
        convert();
        return Arrays.copyOf(this.cookies, this.cookies.length);
    }

    @Override
    public String getHeader(final String name) {
        convert();
        final List<String> values = headers.get(NfcHelper.nfcConverter(name));
        return (values == null) ? null : values.getFirst();
    }

    @Override
    public Enumeration<String> getHeaders(final String name) {
        convert();
        final List<String> values = this.headers.get(NfcHelper.nfcConverter(name));
        return (values == null) ? Collections.emptyEnumeration() : Collections.enumeration(values);
    }

    @Override
    public Enumeration<String> getHeaderNames() {
        convert();
        return Collections.enumeration(this.headers.keySet());
    }

    @Override
    public String getPathInfo() {
        convert();
        return NfcHelper.nfcConverter(getOriginalRequest().getPathInfo());
    }

    @Override
    public String getPathTranslated() {
        convert();
        return NfcHelper.nfcConverter(getOriginalRequest().getPathTranslated());
    }

    @Override
    public String getContextPath() {
        convert();
        return NfcHelper.nfcConverter(getOriginalRequest().getContextPath());
    }

    @Override
    public String getQueryString() {
        convert();
        return NfcHelper.nfcConverter(getOriginalRequest().getQueryString());
    }

    @Override
    public String getRemoteUser() {
        convert();
        return NfcHelper.nfcConverter(getOriginalRequest().getRemoteUser());
    }

    @Override
    public String getRequestedSessionId() {
        convert();
        return NfcHelper.nfcConverter(getOriginalRequest().getRequestedSessionId());
    }

    @Override
    public String getRequestURI() {
        convert();
        return NfcHelper.nfcConverter(getOriginalRequest().getRequestURI());
    }

    @Override
    public StringBuffer getRequestURL() {
        convert();
        return NfcHelper.nfcConverter(getOriginalRequest().getRequestURL());
    }

    /// {@inheritDoc} Only the username is converted to nfc. Password won't be touched!
    @Override
    public void login(final String username, final String password) throws ServletException {
        getOriginalRequest().login(NfcHelper.nfcConverter(username), password);
    }

    @Override
    public String getParameter(final String name) {
        convert();
        final String[] values = this.params.get(NfcHelper.nfcConverter(name));
        return (values == null) ? null : values[0];
    }

    @Override
    public Map<String, String[]> getParameterMap() {
        convert();
        return Map.copyOf(this.params);
    }

    @Override
    public Enumeration<String> getParameterNames() {
        convert();
        return Collections.enumeration(this.params.keySet());
    }

    @Override
    public String[] getParameterValues(final String name) {
        convert();
        return this.params.get(NfcHelper.nfcConverter(name));
    }

    @Override
    public BufferedReader getReader() throws IOException {
        log.debug("getReader()");
        if (isSetupRequest()) {
            return new BufferedReader(new StringReader(normalizeSetupBody(readOriginalBody())));
        }
        return new BufferedReader(new NfcReader(getOriginalRequest().getReader()));
    }

    @Override
    public String getRemoteHost() {
        return NfcHelper.nfcConverter(getRequest().getRemoteHost());
    }

    @Override
    public Part getPart(final String name) throws IOException, ServletException {
        log.debug("getPart({})", name);
        return getOriginalRequest().getPart(name);
    }

    @Override
    public Collection<Part> getParts() throws IOException, ServletException {
        log.debug("getParts()");
        return getOriginalRequest().getParts();
    }

    @Override
    public ServletInputStream getInputStream() throws IOException {

        final String content = readOriginalBody();

        log.debug("Converting InputStream data to NFC.");
        final String nfcConvertedContent = isSetupRequest() ? normalizeSetupBody(content) : NfcHelper.nfcConverter(content);
        return new NfcServletInputStream(new ByteArrayInputStream(nfcConvertedContent.getBytes(StandardCharsets.UTF_8)));
    }

    private String readOriginalBody() throws IOException {
        final String encoding = getOriginalRequest().getCharacterEncoding();
        final Charset charset = encoding == null ? StandardCharsets.UTF_8 : Charset.forName(encoding);
        try (InputStream is = getOriginalRequest().getInputStream()) {
            return new String(is.readAllBytes(), charset);
        }
    }

    private boolean isSetupRequest() {
        final String uri = getOriginalRequest().getRequestURI();
        if (uri == null) {
            return false;
        }
        final String path;
        try {
            path = URLDecoder.decode(uri, StandardCharsets.UTF_8);
        } catch (final IllegalArgumentException exception) {
            return false;
        }
        return path.endsWith("/public/setup") || path.endsWith("/api/public/setup");
    }

    /// NFC-normalizes setup JSON fields except `adminPassword`, which must keep the submitted
    /// code points.
    private String normalizeSetupBody(final String content) {
        try {
            final JsonNode root = JSON_MAPPER.readTree(content);
            if (root instanceof ObjectNode object) {
                object.properties().forEach(entry -> {
                    if (!"adminPassword".equals(entry.getKey()) && entry.getValue().isString()) {
                        object.put(entry.getKey(), NfcHelper.nfcConverter(entry.getValue().asString()));
                    }
                });
                return JSON_MAPPER.writeValueAsString(object);
            }
        } catch (final RuntimeException exception) {
            log.debug("Could not normalize the setup body field by field.");
        }
        return content;
    }

    private HttpServletRequest getOriginalRequest() {
        return (HttpServletRequest) getRequest();
    }

}
