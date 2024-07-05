let nextButton = document.getElementById('next');
let prevButton = document.getElementById('prev');
let signInUpButton = document.getElementById('Signin-Signup');
let carousel = document.querySelector('.carousel');
let listHTML = document.querySelector('.carousel .list');
let seeMoreButtons = document.querySelectorAll('.seeMore');
let backButton = document.getElementById('back');


document.addEventListener("DOMContentLoaded", function() {
    fetch('/api/status/auth')
        .then(response => response.json())
        .then(data => {
            if (data.auth === "true") {
                fetch('/api/fetch/user')
                    .then(response => response.json())
                    .then(userData => {
                        document.querySelector('.dropdown').style.display = 'block';
                        document.querySelector('.dropbtn').innerHTML = `<img class="profile-png" src="images/profile.png"> ${userData.username}`;
                        document.querySelector('.amount-drop span').innerText = `$${userData.balance}`;
                    });
            } else {
                document.getElementById('Signin-Signup').style.display = 'block';
            }
        });
});

nextButton.onclick = function(){
    showSlider('next');
}
prevButton.onclick = function(){
    showSlider('prev');
}

signInUpButton.onclick = function() {
    window.location.assign('/login');
}

let unAcceppClick;
const showSlider = (type) => {
    nextButton.style.pointerEvents = 'none';
    prevButton.style.pointerEvents = 'none';

    carousel.classList.remove('next', 'prev');
    let items = document.querySelectorAll('.carousel .list .item');
    if(type === 'next'){
        listHTML.appendChild(items[0]);
        carousel.classList.add('next');
    }else{
        listHTML.prepend(items[items.length - 1]);
        carousel.classList.add('prev');
    }
    clearTimeout(unAcceppClick);
    unAcceppClick = setTimeout(()=>{
        nextButton.style.pointerEvents = 'auto';
        prevButton.style.pointerEvents = 'auto';
    }, 2000)
}
seeMoreButtons.forEach((button) => {
    button.onclick = function(){
        carousel.classList.remove('next', 'prev');
        carousel.classList.add('showDetail');
    }
});
backButton.onclick = function(){
    carousel.classList.remove('showDetail');
}