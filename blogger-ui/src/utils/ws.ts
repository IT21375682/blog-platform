import { Client } from "@stomp/stompjs";
import type { IMessage } from "@stomp/stompjs"; // <-- type-only import
import SockJS from "sockjs-client";             // <-- default import

const baseURL = import.meta.env.VITE_API_BASE || "http://localhost:8080";

export function connectComments(postId: string, onMessage: (body: any) => void) {
  const client = new Client({
    webSocketFactory: () => new SockJS(`${baseURL}/ws`),
    reconnectDelay: 3000,
    onConnect: () => {
      client.subscribe(`/topic/posts/${postId}/comments`, (msg: IMessage) => {
        try {
          onMessage(JSON.parse(msg.body));
        } catch {
          // ignore parse errors
        }
      });
    },
  });

  client.activate();
  return () => client.deactivate();
}
