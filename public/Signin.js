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
const signin = async () => {
    const myBody = {
      username: document.getElementById("Signin-Email").value,
      password: document.getElementById("Signin-Password").value
    };

    const response = await fetch('http://localhost:8080/login', {
      method: 'POST',
      body: JSON.stringify(myBody),
      headers: {
        'Content-Type': 'application/json'
      }
    });

    const myJson = await response.json();
    if (myJson.status === 'success') {
      window.location.assign('http://localhost:8080/home');
    }
    else {
      alert(myJson.message);
    }
}

const signup = async () => {
  const myBody = {
    username: document.getElementById("SignUp-Name").value,
    email: document.getElementById("Signup-Email").value,
    password: document.getElementById("SignUp-Password").value
  };

  const response = await fetch('http://localhost:8080/signup', {
    method: 'POST',
    body: JSON.stringify(myBody),
    headers: {
      'Content-Type': 'application/json'
    }
  });

  const myJson = await response.json();
  if (myJson.status === 'success') {
    alert("Check your email");
  }
  else {
    alert(myJson.message);
  }
}