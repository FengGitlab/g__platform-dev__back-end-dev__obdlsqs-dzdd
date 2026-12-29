package lab.s2jh.orbita.lsqs.ws;

import com.google.common.collect.Lists;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.server.standard.SpringConfigurator;

import javax.websocket.OnClose;
import javax.websocket.OnOpen;
import javax.websocket.Session;
import javax.websocket.server.ServerEndpoint;
import java.io.IOException;
import java.util.List;

@Component
@ServerEndpoint(value = "/lsqsws", configurator = SpringConfigurator.class)
public class LsqsWebSocket {

    private static List<Session> sessions = Lists.newArrayList();

    @OnOpen
    public void onOpen(Session session) throws IOException {
        sessions.add(session);
    }

    @OnClose
    public void onClose(Session session) {
        sessions.remove(session);
    }

    public synchronized void sendMsg(String msg) {
        for (Session session : sessions) {
            if (session.isOpen()) {
                session.getAsyncRemote().sendText(msg);
            } else {
                onClose(session);
            }
        }
    }

}
