
import { useEffect, useState } from 'react'
import './App.css'

import { loginUser, registerUser } from './auth'
import { discoverUsers, type DiscoverUser } from './discovery'
import MapView from './MapView'
import { apiRequest } from './api'
import { getMyProfile, updateMyProfile } from './profile'

// Describes which authentication screen should be visible.
type AuthMode = 'login' | 'register' | null

// Describes which main screen the logged-in user is viewing.
type Page = 'home' | 'profile'

function App() {
  // --------------------------------------------------
  // 1. AUTHENTICATION STATE
  // Stores the email and password entered in the form.
  // --------------------------------------------------

  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')

  // Displays login, registration, or authentication errors.
  const [authMessage, setAuthMessage] = useState('')

  // Prevents repeated form submissions while a request is running.
  const [isLoading, setIsLoading] = useState(false)

  // A non-empty nickname means the user is logged in.
  const [loggedInUser, setLoggedInUser] = useState('')

  // Controls whether the login/register modal is open.
  const [authMode, setAuthMode] = useState<AuthMode>(null)

  // --------------------------------------------------
  // 2. DISCOVERY STATE
  // Stores the nearby profiles returned by the backend.
  // --------------------------------------------------

  const [users, setUsers] = useState<DiscoverUser[]>([])

  // Indicates that the discovery request is in progress.
  const [isDiscovering, setIsDiscovering] = useState(false)

  // Displays errors when nearby profiles cannot be loaded.
  const [discoveryError, setDiscoveryError] = useState('')

  // --------------------------------------------------
  // 3. PROFILE STATE
  // Stores the nickname and bio displayed on My Profile.
  // --------------------------------------------------

  const [profileBio, setProfileBio] = useState('')
  const [profileNickname, setProfileNickname] = useState('')

  // Controls whether the profile fields can be edited.
  const [editingProfile, setEditingProfile] = useState(false)

  // Tracks profile loading and saving requests.
  const [profileLoading, setProfileLoading] = useState(false)
  const [profileSaving, setProfileSaving] = useState(false)

  // Shows profile errors and save confirmations.
  const [profileMessage, setProfileMessage] = useState('')

  // --------------------------------------------------
  // 4. NAVIGATION AND ACCOUNT MENU STATE
  // Controls the current screen and the side account panel.
  // --------------------------------------------------

  const [accountPanelOpen, setAccountPanelOpen] = useState(false)
  const [currentPage, setCurrentPage] = useState<Page>('home')

  // Keeps a success message visible after returning to the menu.
  const [accountNotice, setAccountNotice] = useState('')

  // --------------------------------------------------
  // 5. CONFIRMATION DIALOG STATE
  // These dialogs prevent accidental logout or deletion.
  // --------------------------------------------------

  const [showLogoutConfirm, setShowLogoutConfirm] = useState(false)
  const [showDeleteConfirm, setShowDeleteConfirm] = useState(false)

  // --------------------------------------------------
  // 6. RESTORE AN EXISTING SESSION
  // When the app opens, check whether a saved token is valid.
  // --------------------------------------------------

  useEffect(() => {
    // Prevents state updates if the component unmounts
    // before the session restoration request finishes.
    let cancelled = false

    async function restoreSession() {
      // The token is saved after a successful login.
      const token = sessionStorage.getItem('nearus_token')

      // Without a token, the visitor is not logged in.
      if (!token) return

      try {
        // Ask the backend to identify the currently logged-in user.
        const user = await apiRequest<{ nickname: string }>(
          '/api/v1/users/me',
        )

        // Update React state only if the component is still mounted.
        if (!cancelled) {
          setLoggedInUser(user.nickname)
        }
      } catch {
        // An invalid or expired token should not remain in storage.
        if (!cancelled) {
          sessionStorage.removeItem('nearus_token')
          setLoggedInUser('')
        }
      }
    }

    // Start session restoration when the app first mounts.
    void restoreSession()

    // Cleanup runs when the component unmounts.
    return () => {
      cancelled = true
    }
  }, [])

  // --------------------------------------------------
  // 7. LOAD NEARBY PROFILES
  // Requests the discoverable profiles from the backend.
  // --------------------------------------------------

  async function loadDiscoverUsers() {
    setIsDiscovering(true)
    setDiscoveryError('')

    try {
      // discoverUsers uses the authenticated API helper.
      const data = await discoverUsers()

      // Save the returned profiles so React renders them.
      setUsers(data.users)
    } catch {
      // Keep the error message friendly rather than exposing
      // raw backend details on the discovery screen.
      setDiscoveryError(
        'Could not load profiles. Please try again.',
      )
    } finally {
      // Always stop the loading indicator.
      setIsDiscovering(false)
    }
  }

  // --------------------------------------------------
  // 8. OPEN MY PROFILE OR EDIT PROFILE
  // Loads the latest profile details from the backend.
  // --------------------------------------------------

  async function openProfile(startEditing: boolean) {
    // Close the side panel while the profile screen is open.
    setAccountPanelOpen(false)

    // Clear previous messages and editing state.
    setProfileMessage('')
    setProfileLoading(true)
    setEditingProfile(false)

    // Display the profile page.
    setCurrentPage('profile')

    try {
      // Retrieve the user's saved profile.
      const profile = await getMyProfile()

      // Populate the form and profile display with saved data.
      setProfileNickname(profile.nickname)
      setProfileBio(profile.bio ?? '')

      // Enter edit mode only when Edit Profile was selected.
      setEditingProfile(startEditing)
    } catch {
      // Show an error if the profile could not be retrieved.
      setProfileMessage(
        'Could not load your profile. Please try again.',
      )
    } finally {
      // Hide the loading indicator when the request finishes.
      setProfileLoading(false)
    }
  }

  // --------------------------------------------------
  // 9. RETURN TO THE ACCOUNT MENU
  // Used by the profile Back button, Cancel, and Save.
  // --------------------------------------------------

  function returnToAccountMenu(message = '') {
    // Show the home screen behind the side panel.
    setCurrentPage('home')

    // Leave edit mode when navigating away from the form.
    setEditingProfile(false)

    // Clear profile-only messages.
    setProfileMessage('')

    // Display a message in the account menu when provided.
    setAccountNotice(message)

    // Open the account panel so the user can choose
    // My Profile, Edit Profile, Log out, or Delete Account.
    setAccountPanelOpen(true)
  }

  // --------------------------------------------------
  // 10. LOG OUT AFTER CONFIRMATION
  // Clears the local session and returns to the public page.
  // --------------------------------------------------

  function performLogout() {
    // Remove the authentication token from this browser tab.
    sessionStorage.removeItem('nearus_token')

    // Clear authentication state.
    setLoggedInUser('')
    setEmail('')
    setPassword('')
    setAuthMessage('')
    setAuthMode(null)

    // Clear discovery data and messages.
    setUsers([])
    setDiscoveryError('')
    setIsDiscovering(false)

    // Clear profile data and editing state.
    setProfileMessage('')
    setProfileNickname('')
    setProfileBio('')
    setEditingProfile(false)
    setProfileLoading(false)
    setProfileSaving(false)

    // Reset navigation and account menu state.
    setCurrentPage('home')
    setAccountPanelOpen(false)
    setAccountNotice('')

    // Close any open confirmation dialogs.
    setShowLogoutConfirm(false)
    setShowDeleteConfirm(false)
  }

  // --------------------------------------------------
  // 11. HANDLE THE MAIN APPLICATION UI
  // Shows the logged-in experience or the public landing page.
  // --------------------------------------------------

  return (
    <main className="app">
      {loggedInUser ? (
        // ==============================================
        // LOGGED-IN EXPERIENCE
        // ==============================================
        <section className="hero">
          {/* Top navigation for logged-in users. */}
          <nav className="navbar account-navbar">
            <a
              className="brand"
              href="/"
              onClick={(event) => {
                // Keep navigation inside the React app.
                event.preventDefault()

                // Return to the home screen.
                setCurrentPage('home')
                setEditingProfile(false)
                setProfileMessage('')
                setAccountPanelOpen(false)
                setAccountNotice('')
              }}
            >
              <span className="brand-icon">N</span>
              <span>nearus</span>
            </a>

            {/* Opens the account side panel. */}
            <button
              type="button"
              className="account-profile-trigger"
              onClick={() => {
                setAccountNotice('')
                setAccountPanelOpen(true)
              }}
              aria-label="Open your account menu"
              aria-expanded={accountPanelOpen}
            >
              <span className="account-trigger-avatar">
                {loggedInUser.charAt(0).toUpperCase()}
              </span>
            </button>
          </nav>

          {currentPage === 'profile' ? (
            // ==========================================
            // MY PROFILE SCREEN
            // ==========================================
            <section className="my-profile-page">
              {/* Lets the user return to the account menu. */}
              <button
                type="button"
                className="secondary-button"
                onClick={() => returnToAccountMenu()}
              >
                ← Back to account menu
              </button>

              <div className="my-profile-heading">
                <p className="preview-kicker">YOUR SPACE</p>

                <h1>
                  My <span>Profile.</span>
                </h1>

                <p className="hero-description">
                  This is your space to express who you are.
                </p>
              </div>

              <div className="my-profile-card">
                {/* Avatar currently uses the first letter of the nickname. */}
                <div className="my-profile-avatar">
                  {(profileNickname || loggedInUser)
                    .charAt(0)
                    .toUpperCase()}
                </div>

                {/* Show the nickname fetched from the backend. */}
                <h2>{profileNickname || loggedInUser}</h2>

                {/* Show the bio, or helpful placeholder text if it is empty. */}
                <p className="my-profile-bio">
                  {profileBio.trim() ||
                    'Your story starts here. Add a bio to tell people a little about yourself.'}
                </p>

                {/* Profile loading status. */}
                {profileLoading && (
                  <p role="status">Loading your profile...</p>
                )}

                {/* Profile error or status message. */}
                {profileMessage && (
                  <p role="status" aria-live="polite">
                    {profileMessage}
                  </p>
                )}

                {editingProfile && (
                  // ====================================
                  // EDIT PROFILE FORM
                  // ====================================
                  <form
                    className="my-profile-edit-form"
                    onSubmit={async (event) => {
                      // Stop the browser from refreshing the page.
                      event.preventDefault()

                      setProfileMessage('')
                      setProfileSaving(true)

                      try {
                        // Send the edited nickname and bio to the backend.
                        const updated = await updateMyProfile({
                          nickname: profileNickname.trim(),
                          bio: profileBio.trim(),
                        })

                        // Update the nickname shown in the navbar and profile.
                        setLoggedInUser(updated.nickname)
                        setProfileNickname(updated.nickname)
                        setProfileBio(updated.bio ?? '')

                        // Return to the account menu with a success message.
                        returnToAccountMenu(
                          'Your profile has been updated successfully.',
                        )
                      } catch (error) {
                        // Display the API error if one is available.
                        setProfileMessage(
                          error instanceof Error
                            ? error.message
                            : 'Could not update your profile. Please try again.',
                        )
                      } finally {
                        // Re-enable the form after saving finishes.
                        setProfileSaving(false)
                      }
                    }}
                  >
                    {/* Nickname input. */}
                    <label className="auth-field">
                      Nickname

                      <input
                        type="text"
                        value={profileNickname}
                        onChange={(event) =>
                          setProfileNickname(event.target.value)
                        }
                        maxLength={30}
                        required
                      />
                    </label>

                    {/* Bio textarea. Its visual styling is controlled by App.css. */}
                    <label className="auth-field">
                      Bio

                      <textarea
                        value={profileBio}
                        onChange={(event) =>
                          setProfileBio(event.target.value)
                        }
                        maxLength={300}
                        rows={4}
                        placeholder="Tell people a little about yourself..."
                      />
                    </label>

                    {/* Save and Cancel actions. */}
                    <div className="hero-actions">
                      <button
                        className="primary-button"
                        type="submit"
                        disabled={
                          profileSaving ||
                          profileLoading ||
                          !profileNickname.trim()
                        }
                      >
                        {profileSaving ? 'Saving...' : 'Save changes'}
                      </button>

                      <button
                        className="secondary-button"
                        type="button"
                        disabled={profileSaving}
                        onClick={() => returnToAccountMenu()}
                      >
                        Cancel
                      </button>
                    </div>
                  </form>
                )}
              </div>
            </section>
          ) : (
            // ==========================================
            // HOME / DISCOVERY SCREEN
            // ==========================================
            <>
              <div className="eyebrow">
                <span className="status-dot" />
                YOU'RE HOME
              </div>

              <h1>
                Welcome, <span>{loggedInUser}.</span>
              </h1>

              {/* Interactive map and location search. */}
              <MapView
                onLocationSearch={(location) => {
                  // MapView currently reports the search text here.
                  // Actual geocoding and map movement can be implemented
                  // in MapView separately.
                  console.log('Search location:', location)
                }}
              />

              <p className="hero-description">
                Your space. Your people. Your next connection starts here.
              </p>

              {/* Nearby profiles section. */}
              <div className="preview-card">
                <div className="preview-top">
                  <div>
                    <p className="preview-kicker">YOUR COMMUNITY</p>
                    <h2>People worth meeting.</h2>
                  </div>

                  <span className="online-count">
                    <span /> Your next connection
                  </span>
                </div>

                {/* Display loading, error, empty, or profile states. */}
                <div className="profile-grid">
                  {isDiscovering ? (
                    <p className="demo-note" role="status">
                      Finding your people...
                    </p>
                  ) : discoveryError ? (
                    <p className="demo-note" role="alert">
                      {discoveryError}
                    </p>
                  ) : users.length === 0 ? (
                    <p className="demo-note">
                      No profiles to show just yet. Check back soon.
                    </p>
                  ) : (
                    users.map((user) => (
                      <article className="profile-card" key={user.id}>
                        {/* Avatar currently uses the nickname initial. */}
                        <div className="avatar avatar-one">
                          {user.nickname.charAt(0).toUpperCase()}
                        </div>

                        <div className="profile-info">
                          <h3>{user.nickname}</h3>

                          <p>
                            {user.bio ||
                              'A new face in the NearUs community.'}
                          </p>
                        </div>

                        <span className="profile-arrow">↗</span>
                      </article>
                    ))
                  )}
                </div>

                {/* Reload the nearby profiles from the API. */}
                <button
                  type="button"
                  className="secondary-button"
                  onClick={() => void loadDiscoverUsers()}
                  disabled={isDiscovering}
                >
                  {isDiscovering ? 'Refreshing...' : 'Refresh people'}
                </button>
              </div>
            </>
          )}
        </section>
      ) : (
        // ==============================================
        // PUBLIC LANDING PAGE
        // Visible when the visitor is not logged in.
        // ==============================================
        <>
          <nav className="navbar">
            <a className="brand" href="/">
              <span className="brand-icon">N</span>
              <span>nearus</span>
            </a>

            <span className="nav-label">A little closer.</span>

            {/* Open the login modal. */}
            <button
              type="button"
              className="login-button"
              onClick={() => {
                setAuthMessage('')
                setAuthMode('login')
              }}
            >
              Log in
            </button>
          </nav>

          <section className="hero">
            <div className="eyebrow">
              <span className="status-dot" />
              YOUR SPACE. YOUR PEOPLE.
            </div>

            <h1>
              Find your people.
              <br />
              <span>Be yourself.</span>
            </h1>

            <p className="hero-description">
              A space to discover genuine connections, meet people nearby,
              and feel a little more at home.
            </p>

            <div className="hero-actions">
              {/* Open the registration modal. */}
              <button
                type="button"
                className="primary-button"
                onClick={() => {
                  setAuthMessage('')
                  setAuthMode('register')
                }}
              >
                Explore NearUs <span>↗</span>
              </button>

              {/* Placeholder button until the How it works section exists. */}
              <button
                type="button"
                className="secondary-button"
                onClick={() => {
                  // Add navigation to a How it works section here later.
                }}
              >
                How it works
              </button>
            </div>

            <div className="privacy-note">
              <span>✳</span> Your privacy comes first. Always.
            </div>

            {/* Public preview of the community. */}
            <div className="preview-card">
              <div className="preview-top">
                <div>
                  <p className="preview-kicker">YOUR COMMUNITY</p>
                  <h2>People worth meeting.</h2>
                </div>

                <span className="online-count">
                  <span /> Your next connection
                </span>
              </div>

              <div className="profile-grid">
                {users.length === 0 ? (
                  <p className="demo-note">
                    A little preview of what connection can feel like.
                  </p>
                ) : (
                  users.map((user) => (
                    <article className="profile-card" key={user.id}>
                      <div className="avatar avatar-one">
                        {user.nickname.charAt(0).toUpperCase()}
                      </div>

                      <div className="profile-info">
                        <h3>{user.nickname}</h3>

                        <p>
                          {user.bio ||
                            'A new face in the NearUs community.'}
                        </p>
                      </div>

                      <span className="profile-arrow">↗</span>
                    </article>
                  ))
                )}
              </div>
            </div>
          </section>

          {/* Footer of the public landing page. */}
          <footer className="footer">
            <span>© 2026 NearUs</span>
            <span>Made for connection. Built with care.</span>
          </footer>
        </>
      )}

      {/* ================================================
          LOGIN / REGISTRATION MODAL
          ================================================ */}
      {authMode !== null && (
        <div
          className="auth-overlay"
          onClick={() => {
            // Clicking outside the card closes the modal.
            setAuthMode(null)
            setAuthMessage('')
          }}
        >
          <section
            className="auth-card"
            role="dialog"
            aria-modal="true"
            aria-labelledby="auth-dialog-title"
            // Prevent clicks inside the card from closing the modal.
            onClick={(event) => event.stopPropagation()}
          >
            {/* Close button in the top-right corner. */}
            <button
              type="button"
              className="auth-close"
              onClick={() => {
                setAuthMode(null)
                setAuthMessage('')
              }}
              aria-label="Close authentication"
            >
              ×
            </button>

            <p className="preview-kicker">WELCOME TO NEARUS</p>

            <h2 id="auth-dialog-title">
              {authMode === 'login'
                ? 'Good to see you.'
                : 'Find your people.'}
            </h2>

            <p className="auth-description">
              {authMode === 'login'
                ? 'Log in to reconnect with your community.'
                : 'Create your space. Be yourself.'}
            </p>

            {/* Switch between login and registration forms. */}
            <div className="auth-tabs">
              <button
                type="button"
                className={
                  authMode === 'login' ? 'auth-tab active' : 'auth-tab'
                }
                onClick={() => {
                  setAuthMode('login')
                  setAuthMessage('')
                }}
              >
                Log in
              </button>

              <button
                type="button"
                className={
                  authMode === 'register' ? 'auth-tab active' : 'auth-tab'
                }
                onClick={() => {
                  setAuthMode('register')
                  setAuthMessage('')
                }}
              >
                Sign up
              </button>
            </div>

            {/* Submit the login or registration request. */}
            <form
              onSubmit={async (event) => {
                // Stop the page from refreshing when the form is submitted.
                event.preventDefault()

                setAuthMessage('')
                setIsLoading(true)

                try {
                  if (authMode === 'login') {
                    // Authenticate the user with the backend.
                    const result = await loginUser({ email, password })

                    // Store the token so authenticated API requests can use it.
                    sessionStorage.setItem('nearus_token', result.token)

                    // Update the UI to the logged-in state.
                    setLoggedInUser(result.nickname)
                    setAuthMode(null)
                    setPassword('')
                    setCurrentPage('home')
                    setEditingProfile(false)
                    setAccountPanelOpen(false)
                    setAccountNotice('')

                    // Load nearby profiles after a successful login.
                    await loadDiscoverUsers()
                  } else {
                    // Read the nickname from the registration form.
                    const formData = new FormData(event.currentTarget)
                    const nickname = String(
                      formData.get('nickname') ?? '',
                    )

                    // Create the account through the backend.
                    const result = await registerUser({
                      nickname,
                      email,
                      password,
                    })

                    // Tell the user registration succeeded and invite them
                    // to log in. Registration does not automatically log in.
                    setAuthMessage(
                      `Account created successfully! You can now log in, ${result.nickname}.`,
                    )
                    setAuthMode('login')
                    setPassword('')
                  }
                } catch (error) {
                  // Convert request errors into readable messages.
                  const message =
                    error instanceof Error ? error.message : ''

                  if (
                    authMode === 'register' &&
                    message.toLowerCase().includes('email')
                  ) {
                    setAuthMessage(
                      'Could not create your account. This email may already be registered.',
                    )
                  } else if (authMode === 'login') {
                    setAuthMessage(
                      'Unable to log in. Please check your email and password.',
                    )
                  } else {
                    setAuthMessage(
                      'We couldn’t create your account. Please try again.',
                    )
                  }
                } finally {
                  // Always restore the submit button after the request.
                  setIsLoading(false)
                }
              }}
            >
              {/* Registration-only nickname field. */}
              {authMode === 'register' && (
                <label className="auth-field">
                  Nickname

                  <input
                    type="text"
                    name="nickname"
                    placeholder="What should we call you?"
                    maxLength={30}
                    required
                  />
                </label>
              )}

              {/* Email field shared by login and registration. */}
              <label className="auth-field">
                Email

                <input
                  type="email"
                  name="email"
                  placeholder="you@example.com"
                  autoComplete="email"
                  value={email}
                  onChange={(event) => setEmail(event.target.value)}
                  required
                />
              </label>

              {/* Password field shared by login and registration. */}
              <label className="auth-field">
                Password

                <input
                  type="password"
                  name="password"
                  placeholder="At least 8 characters"
                  minLength={authMode === 'register' ? 8 : undefined}
                  maxLength={72}
                  autoComplete={
                    authMode === 'login'
                      ? 'current-password'
                      : 'new-password'
                  }
                  value={password}
                  onChange={(event) => setPassword(event.target.value)}
                  required
                />
              </label>

              {/* Display authentication errors or registration success. */}
              {authMessage && (
                <p
                  role="status"
                  aria-live="polite"
                  className="auth-message"
                >
                  {authMessage}
                </p>
              )}

              {/* Disable submission while a request is running. */}
              <button
                className="primary-button auth-submit"
                type="submit"
                disabled={isLoading}
              >
                {isLoading
                  ? authMode === 'login'
                    ? 'Logging in...'
                    : 'Creating account...'
                  : authMode === 'login'
                    ? 'Log in'
                    : 'Create account'}

                {!isLoading && <span>↗</span>}
              </button>
            </form>

            <p className="privacy-note auth-privacy">
              ✳ Your privacy comes first. Always.
            </p>
          </section>
        </div>
      )}

      {/* ================================================
          ACCOUNT SIDE PANEL
          ================================================ */}
      {loggedInUser && accountPanelOpen && (
        <>
          {/* Dark backdrop behind the side panel. */}
          <button
            type="button"
            className="account-panel-backdrop"
            aria-label="Close account menu"
            onClick={() => setAccountPanelOpen(false)}
          />

          <aside
            className="account-panel"
            role="dialog"
            aria-modal="true"
            aria-label="Your account menu"
          >
            <div className="account-panel-header">
              <h2 className="account-panel-title">Your account</h2>

              <button
                type="button"
                className="account-panel-close"
                onClick={() => setAccountPanelOpen(false)}
                aria-label="Close account menu"
              >
                ×
              </button>
            </div>

            {/* Summary of the logged-in user's account. */}
            <div className="account-panel-profile">
              <div className="account-panel-avatar">
                {loggedInUser.charAt(0).toUpperCase()}
              </div>

              <div className="account-panel-user">
                <h3>{loggedInUser}</h3>
                <p>Your NearUs profile</p>
              </div>
            </div>

            {/* Show save confirmation or other account-level notice. */}
            {accountNotice && (
              <p
                className="auth-message"
                role="status"
                aria-live="polite"
              >
                {accountNotice}
              </p>
            )}

            {/* Main account actions. */}
            <div className="account-panel-menu">
              {/* Open the read-only profile screen. */}
              <button
                type="button"
                className="account-panel-item"
                onClick={() => void openProfile(false)}
              >
                <span className="account-panel-item-icon">◉</span>

                <span className="account-panel-item-copy">
                  <strong>My Profile</strong>
                  <small>View your profile and bio</small>
                </span>

                <span className="account-panel-chevron">›</span>
              </button>

              {/* Open the editable profile screen. */}
              <button
                type="button"
                className="account-panel-item"
                onClick={() => void openProfile(true)}
              >
                <span className="account-panel-item-icon">✎</span>

                <span className="account-panel-item-copy">
                  <strong>Edit Profile</strong>
                  <small>Update your nickname and bio</small>
                </span>

                <span className="account-panel-chevron">›</span>
              </button>

              {/* Open the logout confirmation dialog. */}
              <button
                type="button"
                className="account-panel-item"
                onClick={() => setShowLogoutConfirm(true)}
              >
                <span className="account-panel-item-icon">↗</span>

                <span className="account-panel-item-copy">
                  <strong>Log out</strong>
                  <small>Sign out of your account</small>
                </span>

                <span className="account-panel-chevron">›</span>
              </button>

              {/* Open the account deletion information dialog. */}
              <button
                type="button"
                className="account-panel-item danger"
                onClick={() => setShowDeleteConfirm(true)}
              >
                <span className="account-panel-item-icon">!</span>

                <span className="account-panel-item-copy">
                  <strong>Delete Account</strong>
                  <small>Permanently remove your account</small>
                </span>

                <span className="account-panel-chevron">›</span>
              </button>
            </div>
          </aside>
        </>
      )}

      {/* ================================================
          LOGOUT CONFIRMATION DIALOG
          ================================================ */}
      {showLogoutConfirm && (
        <div
          className="confirm-overlay"
          onClick={() => setShowLogoutConfirm(false)}
        >
          <section
            className="confirm-dialog"
            role="alertdialog"
            aria-modal="true"
            aria-labelledby="logout-dialog-title"
            // Clicking inside the dialog should not close it.
            onClick={(event) => event.stopPropagation()}
          >
            <h2 id="logout-dialog-title">Logging out?</h2>

            <p>Are you sure you want to log out of NearUs?</p>

            <div className="confirm-actions">
              {/* Actually perform logout only after confirmation. */}
              <button
                type="button"
                className="confirm-yes"
                onClick={performLogout}
              >
                Yes, sure
              </button>

              {/* Close the dialog without logging out. */}
              <button
                type="button"
                className="confirm-cancel"
                onClick={() => setShowLogoutConfirm(false)}
              >
                Cancel
              </button>
            </div>
          </section>
        </div>
      )}

      {/* ================================================
          DELETE ACCOUNT DIALOG
          ================================================ */}
      {showDeleteConfirm && (
        <div
          className="confirm-overlay"
          onClick={() => setShowDeleteConfirm(false)}
        >
          <section
            className="confirm-dialog"
            role="alertdialog"
            aria-modal="true"
            aria-labelledby="delete-dialog-title"
            // Clicking inside the dialog should not close it.
            onClick={(event) => event.stopPropagation()}
          >
            <h2 id="delete-dialog-title">Delete your account?</h2>

            <p>
              Account deletion is not connected to the backend yet.
              Your account will not be deleted from this dialog.
              We will enable this action after a secure deletion endpoint
              is implemented.
            </p>

            <div className="confirm-actions">
              {/* Intentionally disabled until backend deletion exists. */}
              <button
                type="button"
                className="confirm-yes"
                disabled
              >
                Delete account
              </button>

              {/* Close the dialog and keep the account unchanged. */}
              <button
                type="button"
                className="confirm-cancel"
                onClick={() => setShowDeleteConfirm(false)}
              >
                Cancel
              </button>
            </div>
          </section>
        </div>
      )}
    </main>
  )
}

export default App
