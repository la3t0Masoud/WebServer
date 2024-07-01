document.addEventListener('DOMContentLoaded', () => {
    const signUpButton = document.getElementById('signUp');
    const signInButton = document.getElementById('signIn');
    const container = document.getElementById('container');

    signUpButton.addEventListener('click', () => {
        container.classList.add("right-panel-active");
    });

    signInButton.addEventListener('click', () => {
        container.classList.remove("right-panel-active");
    });
});
document.addEventListener('DOMContentLoaded', () => {
  const signInButton = document.querySelector('.social');
  signInButton.addEventListener('click', () => {
    google.accounts.id.prompt((response) => {
      if (response.status === 'success') {
        // Handle successful sign-in
        console.log('ID Token: ' + response.credential);
      } else {
        // Handle sign-in error
        console.error('Sign-in error:', response.error);
      }
    });
  });
});
