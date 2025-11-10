package web;

public interface RequestHandler {
    public HttpResponse handle(HttpRequest request);
}
