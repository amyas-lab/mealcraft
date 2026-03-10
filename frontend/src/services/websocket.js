import SockJS from 'sockjs-client';
import Stomp from 'stompjs';

let stompClient = null;

export const websocketService = {
    
    connect(onMessageReceived) {
        const socket = new SockJS('http://localhost:8080/ws');
        stompClient = Stomp.over(socket);
        
        stompClient.connect({}, (frame) => {
            console.log('Connected: ' + frame);
        }, (error) => {
            console.log('WebSocket Error: ' + error);
        });
    },

    subscribeToGroup(groupId, callback) {
        if (!stompClient) return;
        return stompClient.subscribe(`/topic/group/${groupId}`, (message) => {
            callback(JSON.parse(message.body));
        });
    },

    sendMessage(groupId, content) {
        if (!stompClient) return;
        stompClient.send(`/app/group/${groupId}/send`, {}, content);
    },

    disconnect() {
        if (stompClient !== null) {
            stompClient.disconnect();
        }
    }
};
