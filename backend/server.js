const express = require('express');
const cors = require('cors');
const dotenv = require('dotenv');
const PythonShell = require('python-shell').PythonShell;
const path = require('path');

dotenv.config();

const app = express();
const PORT = process.env.PORT || 5000;

app.use(cors());
app.use(express.json());

// Search
app.post('/api/search', (req, res) => {
  try {
    const { query } = req.body;
    if (!query) return res.status(400).json({ error: 'Query required' });

    let options = {
      mode: 'text',
      pythonPath: 'python3',
      scriptPath: path.join(__dirname, 'scripts'),
      args: [query]
    };

    PythonShell.run('search_songs.py', options, (err, results) => {
      if (err) return res.status(500).json({ error: err.message });
      try {
        res.json({ success: true, data: JSON.parse(results[0]) });
      } catch (e) {
        res.status(500).json({ error: 'Parse error' });
      }
    });
  } catch (error) {
    res.status(500).json({ error: error.message });
  }
});

// Trending
app.get('/api/trending', (req, res) => {
  try {
    let options = {
      mode: 'text',
      pythonPath: 'python3',
      scriptPath: path.join(__dirname, 'scripts')
    };

    PythonShell.run('trending_songs.py', options, (err, results) => {
      if (err) return res.status(500).json({ error: err.message });
      try {
        res.json({ success: true, data: JSON.parse(results[0]) });
      } catch (e) {
        res.status(500).json({ error: 'Parse error' });
      }
    });
  } catch (error) {
    res.status(500).json({ error: error.message });
  }
});

// Stream URL
app.get('/api/song/:videoId', (req, res) => {
  try {
    const { videoId } = req.params;
    let options = {
      mode: 'text',
      pythonPath: 'python3',
      scriptPath: path.join(__dirname, 'scripts'),
      args: [videoId]
    };

    PythonShell.run('get_song_stream.py', options, (err, results) => {
      if (err) return res.status(500).json({ error: err.message });
      try {
        res.json({ success: true, data: JSON.parse(results[0]) });
      } catch (e) {
        res.status(500).json({ error: 'Parse error' });
      }
    });
  } catch (error) {
    res.status(500).json({ error: error.message });
  }
});

// Health
app.get('/api/health', (req, res) => {
  res.json({ status: 'OK', timestamp: new Date() });
});

app.listen(PORT, () => {
  console.log(`🎵 GPM Backend on port ${PORT}`);
});
