public class Main {
    public static void main(String[] args) throws Exception {
        WebServer server = new WebServer(8080,"/");
        server.createServer();
    }
}
