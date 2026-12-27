package gatekeeper.gateway.service;

public interface EventSink {
    void send(long org,String route,int status,long start,String correlation,boolean replayed);
}
