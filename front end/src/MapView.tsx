
import {
  MapContainer,
  TileLayer,
  useMap,
  Marker,
  Popup,
  useMapEvents,
} from "react-leaflet";
import L from "leaflet";
import "leaflet/dist/leaflet.css";
import { useEffect, useState } from "react";
import type { FormEvent } from "react";
import { discoverUsers, type DiscoverUser } from "./discovery";

// Props received from the parent component.
interface MapViewProps {
  onLocationSearch: (location: string) => void;
}

// Represents a message in the local-only chat preview.
interface ChatMessage {
  id: number;
  text: string;
  own: boolean;
  time: string;
}

// Converts a nickname into a custom Leaflet marker.
// The nickname is escaped before being inserted into HTML.
const profileIcon = (nickname: string) =>
  L.divIcon({
    className: "profile-map-icon",
    html: `
      <div class="map-profile-marker">
        <div class="map-profile-avatar">
          ${escapeHtml(nickname.charAt(0).toUpperCase())}
        </div>
        <span>${escapeHtml(nickname)}</span>
      </div>
    `,
    iconSize: [92, 76],
    iconAnchor: [46, 34],
    popupAnchor: [0, -34],
  });

// Escape HTML special characters to prevent nicknames from being
// interpreted as HTML when used in the custom Leaflet marker.
function escapeHtml(value: string): string {
  const entities: Record<string, string> = {
    "&": "&amp;",
    "<": "&lt;",
    ">": "&gt;",
    '"': "&quot;",
    "'": "&#39;",
  };

  return value.replace(/[&<>"']/g, (char) => entities[char]);
}

// Human-readable labels for the distance bands returned by the backend.
const distanceLabels: Record<DiscoverUser["distanceBand"], string> = {
  WITHIN_300M: "Within 300 m",
  "300_TO_600M": "300 m – 600 m",
  "600M_TO_1KM": "600 m – 1 km",
  OVER_1KM: "Over 1 km",
  DISTANCE_UNAVAILABLE: "Distance unavailable",
};

// Map controls and location event handling.
// This component must be rendered inside MapContainer because it uses
// React Leaflet's useMap and useMapEvents hooks.
function MapControls() {
  const map = useMap();
  const [locationError, setLocationError] = useState("");

  // Listen for browser location results and errors.
  useMapEvents({
    locationfound(event) {
      setLocationError("");

      // Move the map to the user's current browser-reported location.
      map.flyTo(event.latlng, Math.max(map.getZoom(), 15), {
        duration: 0.8,
      });
    },

    locationerror() {
      // Browser location can fail if permission is denied or unavailable.
      setLocationError(
        "Couldn't access your location. Check your browser permission.",
      );
    },
  });

  return (
    <>
      <button
        type="button"
        className="map-locate-button"
        onClick={() => {
          setLocationError("");

          // Ask the browser for the current user's location.
          // This does not automatically update the backend location.
          map.locate({
            setView: true,
            maxZoom: 15,
          });
        }}
      >
        <span aria-hidden="true">◎</span>
        <span>My location</span>
      </button>

      {locationError && (
        <div className="map-status-message" role="status">
          {locationError}
        </div>
      )}
    </>
  );
}

// Demo chat panel. Messages remain in local React state and are not
// sent to the backend or to other users.
function ChatPanel({ onClose }: { onClose: () => void }) {
  const [message, setMessage] = useState("");
  const [messages, setMessages] = useState<ChatMessage[]>([]);
  const [activeTab, setActiveTab] = useState<"chats" | "requests">("chats");

  function sendMessage(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();

    const text = message.trim();

    // Ignore empty messages.
    if (!text) return;

    setMessages((previous) => [
      ...previous,
      {
        id: Date.now(),
        text,
        own: true,
        time: new Date().toLocaleTimeString([], {
          hour: "2-digit",
          minute: "2-digit",
        }),
      },
    ]);

    setMessage("");
  }

  return (
    <aside className="nearus-chat-panel" aria-label="Messages">
      <header className="chat-panel-header">
        <div>
          <p className="chat-eyebrow">YOUR CONNECTIONS</p>
          <h2>Messages</h2>
        </div>

        <button
          type="button"
          className="chat-close-button"
          onClick={onClose}
          aria-label="Close messages"
        >
          ×
        </button>
      </header>

      <div className="chat-tabs">
        <button
          type="button"
          className={activeTab === "chats" ? "active" : ""}
          onClick={() => setActiveTab("chats")}
        >
          Chats
        </button>

        <button
          type="button"
          className={activeTab === "requests" ? "active" : ""}
          onClick={() => setActiveTab("requests")}
        >
          Requests
        </button>
      </div>

      {activeTab === "chats" ? (
        <>
          <div className="chat-conversation-heading">
            <span className="chat-avatar">N</span>
            <div>
              <strong>NearUs notes</strong>
              <p>Just for this preview</p>
            </div>
          </div>

          <div className="chat-message-list" aria-live="polite">
            {messages.length === 0 ? (
              <div className="chat-empty-state">
                <span className="chat-empty-icon">✳</span>
                <h3>Make the first move.</h3>
                <p>
                  Your conversations will live here. Say hello when
                  messaging is connected.
                </p>
              </div>
            ) : (
              messages.map((item) => (
                <div
                  key={item.id}
                  className={`chat-message ${item.own ? "own" : ""}`}
                >
                  <p>{item.text}</p>
                  <time>{item.time}</time>
                </div>
              ))
            )}
          </div>

          <form className="chat-composer" onSubmit={sendMessage}>
            <input
              aria-label="Write a message"
              value={message}
              onChange={(event) => setMessage(event.target.value)}
              placeholder="Write a message..."
              maxLength={1000}
            />

            <button
              type="submit"
              disabled={!message.trim()}
              aria-label="Send demo message"
            >
              ↗
            </button>
          </form>

          <p className="chat-demo-note">
            Preview mode · Messages aren't sent to other users
          </p>
        </>
      ) : (
        <div className="chat-empty-state chat-requests-empty">
          <span className="chat-empty-icon">✉</span>
          <h3>No requests yet</h3>
          <p>New message requests will appear here.</p>
        </div>
      )}
    </aside>
  );
}

export default function MapView({ onLocationSearch }: MapViewProps) {
  const [location, setLocation] = useState("");
  const [profiles, setProfiles] = useState<DiscoverUser[]>([]);
  const [loadingProfiles, setLoadingProfiles] = useState(true);
  const [profileError, setProfileError] = useState("");
  const [chatOpen, setChatOpen] = useState(false);

  // Load nearby profiles when the map screen first mounts.
  useEffect(() => {
    let cancelled = false;

    discoverUsers()
      .then((data) => {
        if (!cancelled) {
          setProfiles(data.users);
          setProfileError("");
        }
      })
      .catch(() => {
        if (!cancelled) {
          setProfileError("Could not load nearby profiles.");
        }
      })
      .finally(() => {
        if (!cancelled) {
          setLoadingProfiles(false);
        }
      });

    // Prevent state updates if this screen unmounts before the request ends.
    return () => {
      cancelled = true;
    };
  }, []);

  // Send the search text to the parent component.
  // Actual geocoding/search behavior depends on that parent implementation.
  function submitSearch(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();

    const search = location.trim();

    if (search) {
      onLocationSearch(search);
    }
  }

  // Only profiles with valid approximate coordinates can be placed on the map.
  // The backend must never return raw GPS coordinates in these fields.
  const mappableProfiles = profiles.filter(
    (profile) =>
      profile.approximateLatitude != null &&
      profile.approximateLongitude != null &&
      Number.isFinite(profile.approximateLatitude) &&
      Number.isFinite(profile.approximateLongitude) &&
      profile.approximateLatitude >= -90 &&
      profile.approximateLatitude <= 90 &&
      profile.approximateLongitude >= -180 &&
      profile.approximateLongitude <= 180,
  );

  return (
    <section
      className="map-view immersive-map-view"
      aria-label="Discover nearby"
    >
      <MapContainer
        center={[17.385, 78.4867]}
        zoom={12}
        className="nearus-map"
        zoomControl={false}
        attributionControl={true}
      >
        <TileLayer
          attribution='&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> contributors'
          url="https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png"
        />

        <MapControls />

        {/* Render a marker for every profile with usable approximate coordinates. */}
        {mappableProfiles.map((profile) => {
          // Use the privacy-safe fields from the backend, not latitude/longitude.
          const position: [number, number] = [
            profile.approximateLatitude!,
            profile.approximateLongitude!,
          ];

          return (
            <Marker
              key={profile.id}
              position={position}
              icon={profileIcon(profile.nickname)}
            >
              <Popup className="nearus-profile-popup">
                <div className="map-profile-popup">
                  <div className="popup-profile-avatar">
                    {profile.nickname.charAt(0).toUpperCase()}
                  </div>

                  <div className="popup-profile-details">
                    <strong>{profile.nickname}</strong>

                    <p>
                      {profile.bio ||
                        "A new face in the NearUs community."}
                    </p>

                    <span className="popup-privacy-note">
                      Approximate map area ·{" "}
                      {distanceLabels[profile.distanceBand]}
                    </span>
                  </div>
                </div>
              </Popup>
            </Marker>
          );
        })}
      </MapContainer>

      {/* Search bar and app branding overlay the map. */}
      <div className="map-top-overlay">
        <form
          className="map-search immersive-map-search"
          onSubmit={submitSearch}
        >
          <span className="map-search-icon" aria-hidden="true">
            ⌕
          </span>

          <input
            type="text"
            value={location}
            onChange={(event) => setLocation(event.target.value)}
            placeholder="Find an area or neighbourhood..."
            aria-label="Search a location"
          />

          {location && (
            <button
              type="button"
              className="map-search-clear"
              onClick={() => setLocation("")}
              aria-label="Clear search"
            >
              ×
            </button>
          )}

          <button type="submit">Search</button>
        </form>

        <div className="map-brand-pill">
          <span className="map-brand-dot" />
          <strong>nearus</strong>
          <span className="map-brand-caption">Find your people.</span>
        </div>
      </div>

      {/* Display loading, error, or empty-map feedback. */}
      {(loadingProfiles ||
        profileError ||
        mappableProfiles.length === 0) && (
        <div className="map-discovery-status" role="status">
          {loadingProfiles
            ? "Finding people nearby..."
            : profileError
              ? profileError
              : profiles.length > 0
                ? "Profiles were found, but none has a usable map position."
                : "No discoverable profiles in this area yet."}
        </div>
      )}

      {/* Bottom map actions. */}
      <div className="map-bottom-overlay">
        <div className="map-live-indicator">
          <span />
          <span>Explore nearby</span>
        </div>

        <button
          type="button"
          className={`chat-launcher ${chatOpen ? "is-open" : ""}`}
          onClick={() => setChatOpen((open) => !open)}
          aria-expanded={chatOpen}
          aria-label={chatOpen ? "Close messages" : "Open messages"}
        >
          <span className="chat-launcher-icon" aria-hidden="true">
            {chatOpen ? "×" : "✉"}
          </span>
          <span>{chatOpen ? "Close chat" : "Messages"}</span>
        </button>
      </div>

      {/* Chat is currently a local demo, not a real messaging feature. */}
      {chatOpen && <ChatPanel onClose={() => setChatOpen(false)} />}
    </section>
  );
}
