
function searchWorkers() {

    let location = document.getElementById("location").value.trim();

    let category = document.getElementById("category").value;

    if (location === "") {

        alert("Please enter your location");
        return;

    }

    if (category === "") {

        alert("Please select a service");
        return;

    }

    alert("Searching for " + category +
          " workers in " + location +
          ". Demo only.");
}


function selectService(service) {

    document.getElementById("category").value = service;

    document.getElementById("location").focus();

    window.scrollTo({
        top: 0,
        behavior: "smooth"
    });
}
