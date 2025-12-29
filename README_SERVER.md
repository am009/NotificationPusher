# Notification Receiver Server

A simple Flask server to receive and display Android notification push messages.

## Installation

1. Install Python 3.7 or higher
2. Install dependencies:
```bash
pip install -r requirements.txt
```

## Usage

1. Start the server:
```bash
python notification_server.py
```

2. The server will start on `http://0.0.0.0:5000`

3. Configure your Android app to use:
   - Local network: `http://YOUR_COMPUTER_IP:5000`
   - Example: `http://192.168.1.100:5000`

## Endpoints

- `POST /on-notification` - Receives notification data
- `GET /health` - Health check endpoint

## Expected JSON Format

```json
{
  "package": "com.example.app",
  "title": "Notification Title",
  "content": "Notification Content",
  "timestamp": 1234567890
}
```

## Notes

- Make sure your Android device and computer are on the same network
- Find your computer's IP address:
  - Windows: `ipconfig`
  - Linux/Mac: `ifconfig` or `ip addr`
