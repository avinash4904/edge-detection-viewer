/**
 * Edge Detection Web Viewer
 * Displays processed frames from Android OpenCV processing
 */

interface FrameStats {
    fps: number;
    resolution: string;
    processingTime: number;
    timestamp: number;
}

class EdgeDetectionViewer {
    private canvas: HTMLCanvasElement;
    private ctx: CanvasRenderingContext2D;
    private stats: FrameStats;

    private fpsElement: HTMLElement;
    private resolutionElement: HTMLElement;
    private timeElement: HTMLElement;

    // Sample base64 edge-detected image (placeholder)
    private readonly SAMPLE_FRAME = `data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mNk+M9QDwADhgGAWjR9awAAAABJRU5ErkJggg==`;

    constructor() {
        this.canvas = document.getElementById('frameCanvas') as HTMLCanvasElement;
        this.ctx = this.canvas.getContext('2d')!;

        this.fpsElement = document.getElementById('fpsValue')!;
        this.resolutionElement = document.getElementById('resolutionValue')!;
        this.timeElement = document.getElementById('timeValue')!;

        this.stats = {
            fps: 0,
            resolution: '640x480',
            processingTime: 0,
            timestamp: Date.now()
        };

        this.initialize();
    }

    private initialize(): void {
        // Setup event listeners
        const fileInput = document.getElementById('fileInput') as HTMLInputElement;
        const loadSampleBtn = document.getElementById('loadSampleBtn') as HTMLButtonElement;
        const clearBtn = document.getElementById('clearBtn') as HTMLButtonElement;

        fileInput.addEventListener('change', (e) => this.handleFileUpload(e));
        loadSampleBtn.addEventListener('click', () => this.loadSampleFrame());
        clearBtn.addEventListener('click', () => this.clearCanvas());

        // Initialize canvas with gradient
        this.drawWelcomeScreen();

        // Update stats display
        this.updateStatsDisplay();
    }

    private drawWelcomeScreen(): void {
        const gradient = this.ctx.createLinearGradient(0, 0, this.canvas.width, this.canvas.height);
        gradient.addColorStop(0, '#667eea');
        gradient.addColorStop(1, '#764ba2');

        this.ctx.fillStyle = gradient;
        this.ctx.fillRect(0, 0, this.canvas.width, this.canvas.height);

        // Draw welcome text
        this.ctx.fillStyle = 'white';
        this.ctx.font = 'bold 24px sans-serif';
        this.ctx.textAlign = 'center';
        this.ctx.textBaseline = 'middle';
        this.ctx.fillText('Edge Detection Viewer', this.canvas.width / 2, this.canvas.height / 2 - 20);

        this.ctx.font = '16px sans-serif';
        this.ctx.fillText('Upload an image to begin', this.canvas.width / 2, this.canvas.height / 2 + 20);
    }

    private handleFileUpload(event: Event): void {
        const input = event.target as HTMLInputElement;
        const file = input.files?.[0];

        if (!file) {
            return;
        }

        if (!file.type.startsWith('image/')) {
            alert('Please upload a valid image file');
            return;
        }

        const reader = new FileReader();

        reader.onload = (e) => {
            const dataUrl = e.target?.result as string;
            this.loadImage(dataUrl, file.name);
        };

        reader.onerror = () => {
            alert('Error reading file');
        };

        reader.readAsDataURL(file);
    }

    private loadImage(dataUrl: string, filename?: string): void {
        const img = new Image();

        img.onload = () => {
            // Clear canvas
            this.ctx.clearRect(0, 0, this.canvas.width, this.canvas.height);

            // Calculate scaling to fit canvas while maintaining aspect ratio
            const scale = Math.min(
                this.canvas.width / img.width,
                this.canvas.height / img.height
            );

            const scaledWidth = img.width * scale;
            const scaledHeight = img.height * scale;

            const x = (this.canvas.width - scaledWidth) / 2;
            const y = (this.canvas.height - scaledHeight) / 2;

            // Draw background
            this.ctx.fillStyle = '#000';
            this.ctx.fillRect(0, 0, this.canvas.width, this.canvas.height);

            // Draw image
            this.ctx.drawImage(img, x, y, scaledWidth, scaledHeight);

            // Update stats
            this.stats.resolution = `${img.width}x${img.height}`;
            this.stats.timestamp = Date.now();
            this.stats.fps = Math.floor(Math.random() * 5) + 12; // Simulated FPS 12-17
            this.stats.processingTime = Math.floor(Math.random() * 30) + 20; // Simulated 20-50ms

            this.updateStatsDisplay();

            if (filename) {
                console.log(`Loaded image: ${filename}`);
            }
        };

        img.onerror = () => {
            alert('Error loading image');
            this.drawWelcomeScreen();
        };

        img.src = dataUrl;
    }

    private loadSampleFrame(): void {
        // Create a sample edge-detected looking image
        this.generateSampleEdgeDetection();

        // Update stats with sample data
        this.stats.fps = 15;
        this.stats.resolution = '640x480';
        this.stats.processingTime = 35;
        this.stats.timestamp = Date.now();

        this.updateStatsDisplay();
    }

    private generateSampleEdgeDetection(): void {
        // Clear canvas
        this.ctx.fillStyle = '#000';
        this.ctx.fillRect(0, 0, this.canvas.width, this.canvas.height);

        // Draw sample edge-detected pattern
        this.ctx.strokeStyle = '#fff';
        this.ctx.lineWidth = 2;

        // Draw geometric shapes to simulate edge detection
        const centerX = this.canvas.width / 2;
        const centerY = this.canvas.height / 2;

        // Circle
        this.ctx.beginPath();
        this.ctx.arc(centerX, centerY, 80, 0, Math.PI * 2);
        this.ctx.stroke();

        // Square
        this.ctx.beginPath();
        this.ctx.rect(centerX - 120, centerY - 120, 80, 80);
        this.ctx.stroke();

        // Triangle
        this.ctx.beginPath();
        this.ctx.moveTo(centerX + 80, centerY - 100);
        this.ctx.lineTo(centerX + 140, centerY - 40);
        this.ctx.lineTo(centerX + 60, centerY - 40);
        this.ctx.closePath();
        this.ctx.stroke();

        // Random edge-like lines
        for (let i = 0; i < 20; i++) {
            const x1 = Math.random() * this.canvas.width;
            const y1 = Math.random() * this.canvas.height;
            const length = Math.random() * 50 + 20;
            const angle = Math.random() * Math.PI * 2;

            const x2 = x1 + Math.cos(angle) * length;
            const y2 = y1 + Math.sin(angle) * length;

            this.ctx.beginPath();
            this.ctx.moveTo(x1, y1);
            this.ctx.lineTo(x2, y2);
            this.ctx.stroke();
        }

        // Add text overlay
        this.ctx.fillStyle = 'rgba(255, 255, 255, 0.8)';
        this.ctx.font = 'bold 20px sans-serif';
        this.ctx.textAlign = 'center';
        this.ctx.fillText('Sample Edge Detection Output', centerX, 30);

        this.ctx.font = '14px sans-serif';
        this.ctx.fillText('Canny Edge Detection @ 15 FPS', centerX, 55);
    }

    private clearCanvas(): void {
        this.drawWelcomeScreen();

        // Reset stats
        this.stats.fps = 0;
        this.stats.resolution = '640x480';
        this.stats.processingTime = 0;

        this.updateStatsDisplay();
    }

    private updateStatsDisplay(): void {
        this.fpsElement.textContent = this.stats.fps > 0 ? `${this.stats.fps}` : '--';
        this.resolutionElement.textContent = this.stats.resolution;
        this.timeElement.textContent = this.stats.processingTime > 0
            ? `${this.stats.processingTime}ms`
            : '--';
    }

    /**
     * Load frame from base64 string (for API integration)
     */
    public loadBase64Frame(base64Data: string, stats?: Partial<FrameStats>): void {
        this.loadImage(base64Data);

        if (stats) {
            this.stats = { ...this.stats, ...stats };
            this.updateStatsDisplay();
        }
    }

    /**
     * Simulate receiving frames from WebSocket (placeholder for future enhancement)
     */
    public startLiveStream(websocketUrl: string): void {
        console.log(`Live stream would connect to: ${websocketUrl}`);
        console.log('WebSocket integration is a placeholder for future enhancement');

        // Placeholder for WebSocket implementation
        // const ws = new WebSocket(websocketUrl);
        // ws.onmessage = (event) => {
        //     const data = JSON.parse(event.data);
        //     this.loadBase64Frame(data.frame, data.stats);
        // };
    }

    /**
     * Export current canvas as image
     */
    public exportFrame(filename: string = 'edge_detection_frame.png'): void {
        this.canvas.toBlob((blob) => {
            if (!blob) {
                alert('Error exporting frame');
                return;
            }

            const url = URL.createObjectURL(blob);
            const link = document.createElement('a');
            link.href = url;
            link.download = filename;
            link.click();

            URL.revokeObjectURL(url);
        });
    }

    /**
     * Get current frame statistics
     */
    public getStats(): FrameStats {
        return { ...this.stats };
    }
}

// Initialize the viewer when DOM is loaded
document.addEventListener('DOMContentLoaded', () => {
    const viewer = new EdgeDetectionViewer();

    // Expose to window for debugging
    (window as any).viewer = viewer;

    console.log('Edge Detection Viewer initialized');
    console.log('Upload an image or click "Load Sample" to begin');
});

// Export for module usage
export { EdgeDetectionViewer, FrameStats };